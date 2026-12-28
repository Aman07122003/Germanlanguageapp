const state = {
  cards: [],
  progress: [],
  currentIndex: 0,
  flipped: false,
  token: localStorage.getItem("wortlern_token")
};

const $ = (selector) => document.querySelector(selector);

async function api(path, options = {}) {
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  if (state.token) headers.Authorization = `Bearer ${state.token}`;
  const response = await fetch(path, { ...options, headers });
  if (!response.ok) {
    let message = "Request failed";
    try {
      const body = await response.json();
      message = body.message || body.error || message;
    } catch (_) {}
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}

function toast(message) {
  const element = $("#toast");
  element.textContent = message;
  element.classList.add("show");
  window.clearTimeout(toast.timeout);
  toast.timeout = window.setTimeout(() => element.classList.remove("show"), 2600);
}

function setView(view) {
  document.querySelectorAll(".nav-item").forEach((item) => item.classList.toggle("active", item.dataset.view === view));
  $("#studyView").classList.toggle("active", view === "study");
  $("#libraryView").classList.toggle("active", view === "library");
  $("#viewTitle").textContent = view === "study" ? "Study deck" : "Vocabulary";
  $("#viewEyebrow").textContent = view === "study" ? "Today’s session" : "Your collection";
}

async function loadCards() {
  try {
    state.cards = await api("/api/cards");
    if (state.token) {
      try { state.progress = await api("/api/progress"); } catch (_) { state.progress = []; }
    }
    renderLibrary();
    renderStudy();
  } catch (error) {
    toast(error.message);
  }
}

function renderStudy() {
  const card = state.cards[state.currentIndex];
  $("#cardProgressText").textContent = `${state.cards.length ? state.currentIndex + 1 : 0} / ${state.cards.length}`;
  $("#cardProgressBar").style.width = state.cards.length ? `${((state.currentIndex + 1) / state.cards.length) * 100}%` : "0%";
  $("#newCount").textContent = state.cards.length;

  if (!card) {
    $("#cardType").textContent = "EMPTY";
    $("#cardArticle").textContent = "";
    $("#cardWord").textContent = "No cards yet";
    $("#cardTranslation").textContent = "Add your first vocabulary card";
    $("#cardTranslation").classList.remove("hidden");
    return;
  }

  state.flipped = false;
  $("#cardType").textContent = card.wordType;
  $("#cardArticle").textContent = card.article || "";
  $("#cardWord").textContent = card.word;
  $("#cardTranslation").textContent = card.translation;
  $("#cardTranslation").classList.add("hidden");
}

function renderLibrary() {
  const search = $("#searchInput").value.trim().toLowerCase();
  const type = $("#difficultyFilter").value;
  const cards = state.cards.filter((card) => {
    const matchesSearch = !search || card.word.toLowerCase().includes(search) || card.translation.toLowerCase().includes(search);
    return matchesSearch && (!type || card.wordType === type);
  });

  $("#emptyLibrary").classList.toggle("hidden", cards.length > 0);
  $("#cardGrid").innerHTML = cards.map((card) => `
    <article class="library-card" data-id="${card.id}">
      <div class="library-card-head">
        <span class="type-label">${escapeHtml(card.wordType)}</span>
        <div class="card-menu">
          <button class="icon-button edit-card" data-id="${card.id}" title="Edit" aria-label="Edit card">✎</button>
          <button class="icon-button delete-card" data-id="${card.id}" title="Delete" aria-label="Delete card">×</button>
        </div>
      </div>
      <h3>${escapeHtml(card.article ? card.article + " " : "")}${escapeHtml(card.word)}</h3>
      <p>${escapeHtml(card.translation)}</p>
      ${card.examples?.length ? `<div class="example"><strong>${escapeHtml(card.examples[0].german)}</strong><span>${escapeHtml(card.examples[0].english)}</span></div>` : ""}
    </article>
  `).join("");
}

function escapeHtml(value) {
  const element = document.createElement("div");
  element.textContent = value ?? "";
  return element.innerHTML;
}

function openCardDialog(card = null) {
  $("#dialogTitle").textContent = card ? "Edit card" : "Add a card";
  $("#cardId").value = card?.id || "";
  $("#wordInput").value = card?.word || "";
  $("#articleInput").value = card?.article || "";
  $("#wordTypeInput").value = card?.wordType || "NOUN";
  $("#translationInput").value = card?.translation || "";
  $("#exampleGermanInput").value = card?.examples?.[0]?.german || "";
  $("#exampleEnglishInput").value = card?.examples?.[0]?.english || "";
  $("#cardDialog").showModal();
}

async function saveCard(event) {
  event.preventDefault();
  const id = $("#cardId").value;
  const german = $("#exampleGermanInput").value.trim();
  const english = $("#exampleEnglishInput").value.trim();
  const body = {
    word: $("#wordInput").value.trim(),
    article: $("#articleInput").value || null,
    wordType: $("#wordTypeInput").value,
    translation: $("#translationInput").value.trim(),
    examples: german || english ? [{ german, english }] : []
  };

  try {
    await api(id ? `/api/cards/${id}` : "/api/cards", {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(body)
    });
    $("#cardDialog").close();
    toast(id ? "Card updated" : "Card added");
    await loadCards();
  } catch (error) { toast(error.message); }
}

async function deleteCard(id) {
  if (!window.confirm("Delete this vocabulary card?")) return;
  try {
    await api(`/api/cards/${id}`, { method: "DELETE" });
    toast("Card deleted");
    await loadCards();
  } catch (error) { toast(error.message); }
}

async function updateStatus(status) {
  const card = state.cards[state.currentIndex];
  if (!card) return;
  if (!state.token) {
    toast("Sign in to save progress");
    $("#authDialog").showModal();
    return;
  }
  try {
    await api(`/api/progress/${card.id}/status?status=${status}`, { method: "PUT" });
    toast(status === "MASTERED" ? "Marked as mastered" : status === "LEARNING" ? "Marked for another review" : "Progress saved");
    state.currentIndex = (state.currentIndex + 1) % state.cards.length;
    renderStudy();
  } catch (error) { toast(error.message); }
}

async function reviewCard() {
  const card = state.cards[state.currentIndex];
  if (!card) return;
  if (!state.token) {
    toast("Sign in to save progress");
    $("#authDialog").showModal();
    return;
  }
  try {
    await api(`/api/progress/${card.id}/review`, { method: "POST" });
    toast("Review recorded");
  } catch (error) { toast(error.message); }
}

async function signIn(event) {
  event.preventDefault();
  const idToken = $("#idTokenInput").value.trim();
  if (!idToken) return toast("Google ID token is required");
  try {
    const result = await api("/api/auth/google", { method: "POST", body: JSON.stringify({ idToken }) });
    state.token = result.accessToken;
    localStorage.setItem("wortlern_token", state.token);
    $("#sessionUser").textContent = result.user.name || result.user.email;
    $("#authButton").textContent = "Sign out";
    $("#authDialog").close();
    toast("Signed in");
    await loadCards();
  } catch (error) { toast(error.message); }
}

async function restoreSession() {
  if (!state.token) return;
  try {
    const user = await api("/api/users/me");
    $("#sessionUser").textContent = user.name || user.email;
    $("#authButton").textContent = "Sign out";
  } catch (_) {
    localStorage.removeItem("wortlern_token");
    state.token = null;
  }
}

$(".nav-item").addEventListener("click", (event) => setView(event.currentTarget.dataset.view));
$(".brand").addEventListener("click", (event) => setView(event.currentTarget.dataset.view));
$("#openAddCard").addEventListener("click", () => openCardDialog());
$("#closeCardDialog").addEventListener("click", () => $("#cardDialog").close());
$("#cancelCardDialog").addEventListener("click", () => $("#cardDialog").close());
$("#cardForm").addEventListener("submit", saveCard);
$("#searchInput").addEventListener("input", renderLibrary);
$("#difficultyFilter").addEventListener("change", renderLibrary);
$("#flipCard").addEventListener("click", () => {
  state.flipped = !state.flipped;
  $("#cardTranslation").classList.toggle("hidden", !state.flipped);
});
$("#reviewButton").addEventListener("click", reviewCard);
document.querySelectorAll(".review-button").forEach((button) => button.addEventListener("click", () => updateStatus(button.dataset.status)));
$("#cardGrid").addEventListener("click", (event) => {
  const editButton = event.target.closest(".edit-card");
  const deleteButton = event.target.closest(".delete-card");
  if (editButton) openCardDialog(state.cards.find((card) => card.id === Number(editButton.dataset.id)));
  if (deleteButton) deleteCard(deleteButton.dataset.id);
});
$("#authButton").addEventListener("click", () => {
  if (state.token) {
    state.token = null;
    localStorage.removeItem("wortlern_token");
    $("#sessionUser").textContent = "Guest";
    $("#authButton").textContent = "Sign in";
    toast("Signed out");
  } else $("#authDialog").showModal();
});
$("#authForm").addEventListener("submit", signIn);
$("#closeAuthDialog").addEventListener("click", () => $("#authDialog").close());
$("#cancelAuthDialog").addEventListener("click", () => $("#authDialog").close());

document.addEventListener("keydown", (event) => {
  if (event.target.matches("input, textarea, select") || $("#cardDialog").open || $("#authDialog").open) return;
  if (event.key === "1") updateStatus("LEARNING");
  if (event.key === "2") updateStatus("REVIEW");
  if (event.key === "3") updateStatus("MASTERED");
  if (event.code === "Space") $("#flipCard").click();
});

restoreSession();
loadCards();
