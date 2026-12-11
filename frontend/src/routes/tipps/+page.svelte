<script>
  import { isAuthenticated, jwt_token } from "../../store";
  import { page } from "$app/stores";
  import { get, writable } from "svelte/store";
  import { onMount } from "svelte";
  import axios from "axios";
  import auth from "../../auth.service";
  import { goto } from "$app/navigation";

  let message = $state();
  let messages = $state([
    { type: "bot", text: "Hallo! Wie kann ich dir helfen?" },
  ]);

  //const api_root = "http://localhost:8080";
  const api_root = get(page).url.origin;

  const toasts = writable([]);

  let loading = $state(true);
  let tipps = $state([]);

  function showToast(message, type = "info") {
    toasts.update((all) => [...all, { id: Date.now(), message, type }]);
    setTimeout(() => {
      toasts.update((all) => all.slice(1));
    }, 3000);
  }

 onMount(() => {
  isAuthenticated.subscribe((auth) => {
    if (auth && get(jwt_token)) {
      loadTipps();
    }
  });
});

  async function loadTipps() {
    try {
      const token = get(jwt_token);
      const response = await axios.get(api_root + "/api/cycle/tipps", {
        headers: { Authorization: `Bearer ${token}` },
      });
      tipps = response.data;
      loading = false;
    } catch (error) {
      console.error(error);
      showToast("Fehler beim Laden der Tipps", "error");
    }
  }

  function chat() {
    if (!message.trim()) return;
    messages.push({ type: "user", text: message });
    let query = "?message=" + encodeURIComponent(message);
    message = "";

    axios
      .get(api_root + "/api/chat" + query, {
        headers: {
          Authorization: "Bearer " + $jwt_token,
        },
      })
      .then((response) => {
        messages.push({ type: "bot", text: response.data });
      })
      .catch((error) => {
        console.error(error);
        messages.push({
          type: "bot",
          text: "Es gab ein Problem bei der Anfrage.",
        });
      });
  }
</script>

<div class="gpt-tipps">
  <h1>Deine personalisierten Tipps</h1>
  <p class="info-text">
    Hier findest du Empfehlungen und Tipps basierend auf deinem Zyklus und
    deinen Zielen.
  </p>

  {#if loading}
    <div class="spinner-wrapper">
      <div class="spinner-flower" aria-label="Tipps werden geladen...">✿</div>
      <p class="spinner-text">Deine personalisierten Tipps werden geladen...</p>
    </div>
  {:else if !tipps.tipps || tipps.tipps.length === 0}
    <p class="info-text">
      Ups! Deine Tipps konnten nicht geladen werden. Versuch's später nochmal.
    </p>
  {:else}
    <div class="tipps-meta">
      <span
        class="meta-pill {`phase-${tipps.cyclePhase?.toLowerCase?.()}` ?? ''}"
      >
        Phase: {tipps.cyclePhase}
      </span>
      <span class="meta-pill tag">Tag {tipps.cycleLength}</span>
    </div>

    <div class="tipps-container">
      {#each tipps.tipps as tipp}
        <div class="tip-item">
          <h4>{tipp.title}</h4>
          <p>{tipp.description}</p>
        </div>
      {/each}
    </div>
  {/if}
</div>

<div class="chat-section">
  <h2>Stell Cylo deine Fragen</h2>

  <div class="chat-area">
    <div class="chat-messages">
      {#each messages as msg}
        <div class="message {msg.type}">{msg.text}</div>
      {/each}
    </div>

    <form on:submit|preventDefault={chat} class="chat-form">
      <input
        type="text"
        bind:value={message}
        class="chat-input"
        placeholder="Stelle mir eine Frage zu deinem Zyklus, Ernährung oder Bewegung..."
      />
      <button class="btn-send" type="submit">Senden</button>
    </form>
  </div>
</div>

<style>
  .gpt-tipps {
    background: var(--background-card);
    padding: 3rem;
    margin-top: 3rem;
    margin-bottom: 3rem;
    border-radius: var(--border-radius);
    box-shadow: var(--shadow-light);
    max-width: 1000px;
    margin-left: auto;
    margin-right: auto;
    font-family: var(--font-family-base);
  }

  .gpt-tipps h1 {
    font-size: 2rem;
    font-weight: 700;
    margin-bottom: 2rem;
    color: var(--text-color);
    text-align: center;
  }

  .info-text {
    text-align: center;
    font-size: 1rem;
    color: #777;
    margin-top: 1rem;
  }

  .tipps-meta {
    display: flex;
    justify-content: center;
    gap: 1rem;
    margin-bottom: 2rem;
    flex-wrap: wrap;
  }

  .meta-pill {
    display: inline-block;
    padding: 0.4rem 1.2rem;
    border-radius: 999px;
    font-size: 0.9rem;
    font-weight: 600;
    transition: var(--transition);
    border: 1px solid rgba(0, 0, 0, 0.05);
    box-shadow: var(--shadow-light);
  }

  .meta-pill.tag {
    background: var(--accent-color);
    color: var(--text-color);
    border: 1px solid rgba(124, 156, 141, 0.25);
  }

  .phase-menstruation {
    background: #ff7da6;
    color: white;
  }

  .phase-follicular {
    background: #a0c4ff;
    color: #1a1a1a;
  }

  .phase-ovulation {
    background: #b5ead7;
    color: #1a1a1a;
  }

  .phase-luteal {
    background: #ffc6ff;
    color: #1a1a1a;
  }

  .phase-idk {
    background: var(--muted-color);
    color: var(--text-color);
  }

  .tipps-container {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 2rem;
    margin-top: 1.5rem;
  }

  .tip-item {
    background: var(--background-light);
    padding: 1.8rem;
    border-radius: var(--border-radius);
    box-shadow: var(--shadow-light);
    border-left: 5px solid var(--primary-color);
    transition: var(--transition);
    display: flex;
    flex-direction: column;
    gap: 0.8rem;
  }

  .tip-item h4 {
    font-size: 1.2rem;
    color: var(--primary-color);
    margin-bottom: 0.3rem;
  }

  .tip-item p {
    color: var(--text-color);
    font-size: 1rem;
    line-height: 1.6;
  }

  @media (max-width: 768px) {
    .tipps-container {
      grid-template-columns: 1fr;
    }
  }

  .phase-buttons {
    display: flex;
    justify-content: center;
    gap: 1rem;
    flex-wrap: wrap;
    margin-top: 3rem;
  }

  .phase-buttons button {
    padding: 0.6rem 1.4rem;
    border: none;
    border-radius: 999px;
    background: var(--accent-color);
    color: var(--text-color);
    font-weight: 600;
    box-shadow: var(--shadow-light);
    cursor: pointer;
    transition: all 0.2s ease-in-out;
  }

  .phase-buttons button:hover {
    background: var(--accent-hover);
  }

  .phase-buttons button.selected {
    background: var(--primary-color);
    color: white;
  }

  .archived-tipps {
    margin-top: 2rem;
    background: var(--background-light);
    border-radius: var(--border-radius);
    padding: 2rem;
    box-shadow: var(--shadow-light);
  }

  .archived-tipps h3 {
    font-size: 1.4rem;
    margin-bottom: 1rem;
    color: var(--primary-color);
    text-align: center;
  }

  .category-group {
    margin-bottom: 1.5rem;
  }

  .category-group h4 {
    color: var(--primary-hover);
    margin-bottom: 0.5rem;
  }

  .category-group ul {
    list-style: none;
    padding: 0;
  }

  .category-group li {
    background: white;
    margin-bottom: 0.6rem;
    padding: 0.8rem;
    border-radius: 10px;
    box-shadow: var(--shadow-light);
  }

  .spinner-wrapper {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 0.6rem;
    padding: 2rem 0;
  }

  .spinner-flower {
    font-size: 3rem;
    animation: rotateFlower 2s linear infinite;
    color: var(--primary-color);
  }

  .spinner-text {
    font-size: 1rem;
    color: #777;
    font-style: italic;
    text-align: center;
  }

  @keyframes rotateFlower {
    0% {
      transform: rotate(0deg);
    }
    100% {
      transform: rotate(360deg);
    }
  }

  .category-summary {
    background: var(--background-light);
    border-left: 4px solid var(--primary-color);
    padding: 1rem 1.2rem;
    border-radius: 12px;
    margin-bottom: 1rem;
    font-size: 0.95rem;
    line-height: 1.6;
    color: var(--text-color);
    font-style: normal;
    box-shadow: var(--shadow-light);
    white-space: pre-line;
  }
  .chat-section {
    margin-top: 4rem;
    padding: 3rem;
    background: var(--background-card);
    border-radius: var(--border-radius);
    box-shadow: var(--shadow-light);
    max-width: 1000px;
    margin-left: auto;
    margin-right: auto;
  }

  .chat-section h2 {
    font-size: 1.8rem;
    color: var(--primary-color);
    text-align: center;
    margin-bottom: 2rem;
  }

  .chat-area {
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }

  .chat-messages {
    max-height: 300px;
    overflow-y: auto;
    background: var(--background-light);
    padding: 1rem;
    border-radius: var(--border-radius);
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
    border: 1px solid #e0e0e0;
  }

  .message {
    padding: 0.6rem 1rem;
    border-radius: 1rem;
    max-width: 75%;
    white-space: pre-wrap;
    font-size: 0.95rem;
    line-height: 1.4;
  }

  .message.user {
    background-color: var(--primary-color);
    color: white;
    align-self: flex-end;
  }

  .message.bot {
    background-color: #6c757d;
    color: white;
    align-self: flex-start;
  }

  .info-text {
    text-align: center;
    font-size: 1.1rem;
    color: var(--text-color);
    margin-bottom: 2rem;
    max-width: 700px;
    margin-left: auto;
    margin-right: auto;
  }

  .chat-form {
    display: flex;
    gap: 1rem;
  }

  .chat-input {
    flex: 1;
    padding: 0.7rem 1rem;
    border-radius: var(--border-radius);
    border: 1px solid #ccc;
    font-size: 1rem;
  }

  .btn-send {
    background-color: var(--primary-color);
    color: white;
    border: none;
    border-radius: var(--border-radius);
    padding: 0 1.2rem;
    font-size: 1rem;
    cursor: pointer;
  }
</style>
