<script>
  import axios from "axios";
  import { onMount } from "svelte";
  import { get } from "svelte/store";
  import { isAuthenticated, jwt_token } from "../../store";

  let searchQuery = "";
  let searchResults = [];
  let followedUsers = [];
  let requestedUsers = [];

  onMount(() => {
    if ($isAuthenticated) {
      loadFollowedUsers();
      loadRequestedUsers();
    }
  });

  async function loadFollowedUsers() {
    const token = get(jwt_token);
    const res = await axios.get(`/api/user/following`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    followedUsers = res.data;
  }

  async function loadRequestedUsers() {
    const token = get(jwt_token);
    const res = await axios.get(`/api/user/requested`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    requestedUsers = res.data;
  }

  async function searchUsers() {
    const token = get(jwt_token);
    const res = await axios.get(`/api/user/search?query=${searchQuery}`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    searchResults = res.data;
  }

  async function follow(id) {
    const token = get(jwt_token);
    await axios.post(`/api/user/follow/${encodeURIComponent(id)}`, null, {
      headers: { Authorization: `Bearer ${token}` },
    });

    // UI direkt aktualisieren
    const userFromSearch = searchResults.find((u) => u.id === id);
    if (userFromSearch) userFromSearch.followedByMe = true;

    const userFromRequests = requestedUsers.find((u) => u.id === id);
    if (userFromRequests) {
      requestedUsers = requestedUsers.filter((u) => u.id !== id);
      followedUsers = [...followedUsers, userFromRequests];
    } else {
      // Fallback für andere Quellen
      const newUser = searchResults.find((u) => u.id === id);
      if (newUser) followedUsers = [...followedUsers, newUser];
    }
  }

 async function unfollow(id) {
  const token = get(jwt_token);
  await axios.post(`/api/user/unfollow/${encodeURIComponent(id)}`, null, {
    headers: { Authorization: `Bearer ${token}` },
  });

  // In Suchergebnissen: Follow-Button zurücksetzen
  const userFromSearch = searchResults.find((u) => u.id === id);
  if (userFromSearch) userFromSearch.followedByMe = false;

  // Aus "followedUsers" entfernen
  followedUsers = followedUsers.filter((u) => u.id !== id);

  // Falls (fälschlich) noch in requestedUsers: auch dort entfernen
  requestedUsers = requestedUsers.filter((u) => u.id !== id);
}

</script>


<div class="friend-container">
  <h2 class="section-title">Freunde finden</h2>
  <div class="search-area">
    <input
      type="text"
      bind:value={searchQuery}
      placeholder="Nickname eingeben..."
      class="search-input"
    />
    <button class="btn-primary" on:click={searchUsers}>Suchen</button>
  </div>

  {#each searchResults as user}
    <div class="friend-card">
      <div>
        <strong>{user.nickname}</strong><br />
        <small class="text-muted">{user.bio}</small>
      </div>
      {#if user.followedByMe}
        <button class="btn-outline-danger" on:click={() => unfollow(user.id)}
          >Entfolgen</button
        >
      {:else}
        <button class="btn-outline-success" on:click={() => follow(user.id)}
          >Folgen</button
        >
      {/if}
    </div>
  {/each}

  <h2 class="section-title">Deine Freunde</h2>
  {#if followedUsers.length === 0}
    <p class="text-muted">Noch keine Freunde gefunden.</p>
  {:else}
    {#each followedUsers as user}
      <div class="friend-card">
        <div
          class="friend-link"
          on:click={() =>
            (window.location.href = `/profile?id=${encodeURIComponent(user.id)}`)}
        >
          <strong>{user.nickname}</strong>
        </div>
        <button class="btn-outline-danger" on:click={() => unfollow(user.id)}
          >Entfolgen</button
        >
      </div>
    {/each}
  {/if}

  <h2 class="section-title">Freundschaftsanfragen</h2>
  {#if requestedUsers.length === 0}
    <p class="text-muted">Keine offenen Anfragen.</p>
  {:else}
    {#each requestedUsers as user}
      <div class="friend-card">
        <div><strong>{user.nickname}</strong></div>
        <button class="btn-outline-success" on:click={() => follow(user.id)}
          >Folgen</button
        >
      </div>
    {/each}
  {/if}
</div>

<style>
  .friend-container {
    max-width: 720px;
    margin: auto;
    padding: 2rem;
    background-color: #f7f4ef;
    border-radius: 2rem;
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.05);
  }

  .section-title {
    font-size: 1.5rem;
    color: #7c9c8d;
    margin-bottom: 1rem;
    font-weight: 600;
  }

  .search-area {
    display: flex;
    gap: 0.5rem;
    margin-bottom: 2rem;
  }

  .search-input {
    flex: 1;
    padding: 0.6rem 1rem;
    border-radius: 2rem;
    border: 1px solid #ccc;
    font-size: 1rem;
  }

  .friend-card {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 1rem 0;
    border-bottom: 1px solid #eee;
  }

  .friend-link {
    cursor: pointer;
    color: #333;
  }

  .friend-link:hover {
    text-decoration: underline;
    color: #7c9c8d;
  }

  .btn-primary {
    background-color: #fbd9e5;
    border: none;
    color: #7c9c8d;
    padding: 0.6rem 1.2rem;
    border-radius: 2rem;
    font-weight: 600;
    transition: background 0.3s ease;
  }

  .btn-primary:hover {
    background-color: #f8c8d5;
  }

  .btn-outline-success,
  .btn-outline-danger {
    border: 2px solid;
    border-radius: 2rem;
    padding: 0.4rem 1rem;
    font-weight: 500;
    background-color: transparent;
    transition: all 0.3s ease;
  }

  .btn-outline-success {
    border-color: #7c9c8d;
    color: #7c9c8d;
  }

  .btn-outline-success:hover {
    background-color: #e0eee8;
  }

  .btn-outline-danger {
    border-color: #e996a7;
    color: #e996a7;
  }

  .btn-outline-danger:hover {
    background-color: #fde8ed;
  }

  .text-muted {
    color: #999;
    font-size: 0.9rem;
  }
</style>
