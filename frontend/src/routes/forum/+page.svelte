<script>
  import { goto } from "$app/navigation";
  import { page } from "$app/stores";
  import axios from "axios";
  import { onMount } from "svelte";
  import { get, writable } from "svelte/store";
  import { isAuthenticated, jwt_token, user } from "../../store";

  let posts = [];
  let newPostText = "";
  const toasts = writable([]);
  let loadingPosts = true;
  const api_root = get(page).url.origin;
  $: currentUser = $user;

  // Zeige nur eigene Inhalte löschbar
  function isCurrentUserContent(userId) {
    const current = get(user);
    return (
      userId === current?.id ||
      userId === current?.sub ||
      userId === current?._id
    );
  }

  onMount(() => {
    const auth = get(isAuthenticated);
    const currentUser = get(user);

    if (
      !auth ||
      !currentUser?.user_roles?.includes("user") ||
      currentUser?.user_roles?.includes("admin")
    ) {
      alert("Zugriff verweigert.");
      goto("/admin");
    } else {
      fetchPosts();
    }
  });

  function showToast(message, type = "info") {
    toasts.update((all) => [...all, { id: Date.now(), message, type }]);
    setTimeout(() => {
      toasts.update((all) => all.slice(1));
    }, 3000);
  }

  async function fetchPosts() {
    loadingPosts = true;
    try {
      const token = get(jwt_token);
      const res = await axios.get(api_root + "/api/forum/posts", {
        headers: { Authorization: `Bearer ${token}` },
      });
      console.log("Friend posts response:", res.data);
      posts = res.data;
    } catch (err) {
      console.error(err);
      showToast("Fehler beim Laden der Beiträge", "error");
    } finally {
      loadingPosts = false;
    }
  }

  async function createPost() {
    if (!newPostText.trim()) return;
    try {
      const token = get(jwt_token);
      const profile = get(user);

      await axios.post(
        api_root + "/api/forum/posts",
        {
          text: newPostText,
          nickname: profile.nickname,
          userId: profile.id,
          cycleDay: profile.cycleDay,
          cyclePhase: profile.cyclePhase,
        },
        {
          headers: { Authorization: `Bearer ${token}` },
        },
      );

      newPostText = "";
      fetchPosts();
      showToast("Beitrag veröffentlicht", "success");
    } catch (err) {
      console.error(err);
      showToast("Fehler beim Erstellen des Beitrags", "error");
    }
  }

  async function addComment(postId, commentText) {
    if (!commentText.trim()) return;
    try {
      const token = get(jwt_token);
      const profile = get(user);

      await axios.post(
        `${api_root}/api/forum/posts/${postId}/comments`,
        {
          text: commentText,
          nickname: profile.nickname,
          userId: profile.id,
          cycleDay: profile.cycleDay,
          cyclePhase: profile.cyclePhase,
        },
        {
          headers: { Authorization: `Bearer ${token}` },
        },
      );
      fetchPosts();
    } catch (err) {
      console.error(err);
      showToast("Fehler beim Kommentieren", "error");
    }
  }

  async function deletePost(postId) {
    try {
      const token = get(jwt_token);
      await axios.delete(`${api_root}/api/forum/posts/${postId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      showToast("Beitrag gelöscht", "success");
      fetchPosts();
    } catch (err) {
      console.error(err);
      showToast("Fehler beim Löschen", "error");
    }
  }

  async function deleteComment(postId, commentIndex) {
    try {
      const token = get(jwt_token);
      await axios.delete(
        `${api_root}/api/forum/posts/${postId}/comments/${commentIndex}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        },
      );
      showToast("Kommentar gelöscht", "success");
      fetchPosts();
    } catch (err) {
      console.error(err);
      showToast("Fehler beim Löschen des Kommentars", "error");
    }
  }
</script>

<div class="forum-wrapper">
  <h2>🪷 Cylo Forum</h2>

  <div class="post-creator">
    <textarea bind:value={newPostText} placeholder="Was möchtest du teilen?"></textarea>
    <button on:click={createPost}>Posten</button>
  </div>

  {#if loadingPosts}
    <p class="text-muted">Lade Beiträge...</p>
  {:else if posts.length === 0}
    {#if get(user)?.followedByMe?.length === 0}
      <p class="text-muted">Du folgst noch niemandem. Folge anderen, um Beiträge zu sehen!</p>
    {:else}
      <p class="text-muted">Noch keine Beiträge von deinen Freunden.</p>
    {/if}
  {:else}
    {#each posts as post (post.id)}
      <div class="forum-post">
        <div class="post-header">
          <div>
            <strong>{post.nickname}</strong>
            <div class="meta">Tag {post.cycleDay} – {post.cyclePhase}</div>
            <div class="meta">{new Date(post.createdAt).toLocaleString()}</div>
          </div>
          {#if isCurrentUserContent(post.userId)}
            <button class="btn btn-sm btn-outline-danger" on:click={() => deletePost(post.id)}>
              Beitrag löschen
            </button>
          {/if}
        </div>

        <p class="post-text">{post.text}</p>

        <div class="comment-section">
          <h6>Kommentare</h6>
          {#each post.comments as comment, i}
            <div class="comment">
              <div>
                <strong>{comment.nickname}</strong>
                <span class="meta">(Tag {comment.cycleDay} – {comment.cyclePhase})</span>
                            <div class="meta">{new Date(post.createdAt).toLocaleString()}</div>

              </div>
              <div>{comment.text}</div>
              {#if isCurrentUserContent(comment.userId)}
                <button class="btn btn-link text-danger btn-sm" on:click={() => deleteComment(post.id, i)}>
                  Kommentar löschen
                </button>
              {/if}
            </div>
          {/each}
          <input
            type="text"
            placeholder="Kommentieren..."
            on:keydown={(e) => {
              if (e.key === "Enter") {
                addComment(post.id, e.target.value);
                e.target.value = "";
              }
            }}
          />
        </div>
      </div>
    {/each}
  {/if}
</div>

<style>
  .forum-wrapper {
    max-width: 760px;
    margin: 2rem auto;
    padding: 1rem;
    background: #fdfcf9;
    font-family: "Inter", sans-serif;
  }

  h2 {
    text-align: center;
    color: #7c9c8d;
    font-size: 2rem;
    margin-bottom: 2rem;
  }

  .post-creator {
    background: #fff;
    padding: 1rem;
    border-radius: 1rem;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
    margin-bottom: 2rem;
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }

  .post-creator textarea {
    resize: none;
    height: 100px;
    padding: 0.75rem 1rem;
    border-radius: 0.75rem;
    border: 1px solid #ccc;
    font-size: 1rem;
    background: #fff;
  }

  .post-creator button {
    align-self: flex-end;
    background: #7c9c8d;
    color: white;
    border: none;
    padding: 0.5rem 1.5rem;
    border-radius: 999px;
    cursor: pointer;
  }

  .forum-post {
    background: #fff;
    padding: 1.2rem;
    margin-bottom: 2rem;
    border-radius: 1.25rem;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.06);
  }

  .post-header {
    display: flex;
    justify-content: space-between;
    align-items: start;
    margin-bottom: 0.5rem;
  }

  .post-header .meta {
    font-size: 0.85rem;
    color: #999;
  }

  .post-text {
    margin: 1rem 0;
    font-size: 1rem;
    color: #444;
    white-space: pre-wrap;
  }

  .comment-section h6 {
    margin-bottom: 0.75rem;
    color: #888;
    font-size: 0.95rem;
  }

  .comment {
    background: #f7f4ef;
    border-radius: 0.75rem;
    padding: 0.75rem;
    margin-bottom: 0.75rem;
    font-size: 0.95rem;
  }

  .comment .meta {
    font-size: 0.8rem;
    color: #888;
  }

  .comment-section input {
    margin-top: 0.5rem;
    border-radius: 999px;
    border: 1px solid #ccc;
    padding: 0.5rem 1rem;
    width: 100%;
  }

  .btn-outline-danger {
    border: none;
    background: none;
    color: #c44;
    font-weight: bold;
    cursor: pointer;
  }

  .btn-link {
    padding: 0;
    background: none;
    border: none;
    cursor: pointer;
  }
</style>
