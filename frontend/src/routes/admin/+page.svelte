<script>
  import { goto } from "$app/navigation";
  import axios from "axios";
  import { onMount } from "svelte";
  import { get } from "svelte/store";
  import { jwt_token } from "../../store";

  let users = [];
  let posts = [];
  let loading = true;
  const api_root = window.location.origin;

  async function loadAdminData() {
    try {
      const token = get(jwt_token);
      const headers = { Authorization: `Bearer ${token}` };

      // ✅ Admin-Check via /api/user/me
      const me = await axios.get(`${api_root}/api/user/me`, { headers });
      if (me.data.role !== "ADMIN") {
        console.warn("⚠️ Zugriff verweigert – keine Admin-Rechte");
        goto("/"); // Umleitung
        return;
      }

      const [userRes, postRes] = await Promise.all([
        axios.get(`${api_root}/api/admin/users`, { headers }),
        axios.get(`${api_root}/api/admin/posts`, { headers }),
      ]);

      users = userRes.data;
      posts = postRes.data;
    } catch (err) {
      console.error("Admin-Daten konnten nicht geladen werden:", err);
    } finally {
      loading = false;
    }
  }

  async function deletePost(id) {
    if (!confirm("Diesen Beitrag wirklich löschen?")) return;
    try {
      const token = get(jwt_token);
      await axios.delete(`${api_root}/api/admin/posts/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      posts = posts.filter((p) => p.id !== id);
    } catch (err) {
      console.error("Fehler beim Löschen des Posts:", err);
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
      posts = posts.map((p) => {
        if (p.id === postId) {
          p.comments.splice(commentIndex, 1);
        }
        return p;
      });
    } catch (err) {
      console.error("Fehler beim Löschen des Kommentars:", err);
    }
  }

  onMount(loadAdminData);
</script>

{#if loading}
  <div class="cylo-loader">
    <p>Lade Admin-Daten...</p>
  </div>
{:else}
  <div class="cylo-admin container">
    <h2 class="cylo-heading">Nutzerverwaltung</h2>
    <ul class="cylo-list">
      {#each users as u}
        <li class="cylo-list-item">
          <div>
            <strong>{u.nickname}</strong><br />
            <small>{u.email}</small>
          </div>
          <span class="cylo-role">{u.role}</span>
        </li>
      {/each}
    </ul>

    <h2 class="cylo-heading mt-5">Forum-Beiträge</h2>
    <ul class="cylo-list">
      {#each posts as p}
        <li class="cylo-list-item flex-column">
          <div
            class="d-flex justify-content-between align-items-start w-100 mb-2"
          >
            <div>
              <strong>{p.nickname}</strong><br />
             <br
              />
              <span class="post-date"
                >{new Date(p.createdAt).toLocaleString()}</span
              ><br />
          <div class="mt-2 post-content">„<strong>{p.text}</strong>“</div>
            </div>
            <button class="btn-delete" on:click={() => deletePost(p.id)}>
              Beitrag löschen
            </button>
          </div>

          {#if p.comments?.length > 0}
            <div class="comment-wrapper">
              <h6 class="comment-title">Kommentare</h6>
              {#each p.comments as c, i}
                <div class="comment">
                  <div class="comment-text">
                    <strong>{c.nickname}</strong><br />
                  
                    <br />
                    <span class="comment-date"
                      >{new Date(c.createdAt).toLocaleString()}</span
                    ><br />
                <div class="mt-1 comment-content">„<strong>{c.text}</strong>“</div>
                  </div>
                  <button
                    class="btn-delete btn-sm"
                    on:click={() => deleteComment(p.id, i)}
                  >
                    Kommentar löschen
                  </button>
                </div>
              {/each}
            </div>
          {/if}
        </li>
      {/each}
    </ul>
  </div>
{/if}

<style>
  .cylo-admin {
    background-color: #f7f4ef;
    border-radius: 12px;
    padding: 2rem;
    box-shadow: 0 0 12px rgba(124, 156, 141, 0.1);
  }

  .cylo-heading {
    color: #7c9c8d;
    font-weight: bold;
    font-size: 1.5rem;
    margin-bottom: 1rem;
  }

  .cylo-list {
    list-style: none;
    padding: 0;
    margin: 0;
  }

  .cylo-list-item {
    background-color: #ffffff;
    border: 1px solid #e2e2e2;
    border-radius: 10px;
    padding: 1rem;
    margin-bottom: 1rem;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .cylo-role {
    background-color: #aeeca9;
    color: #ffffff;
    font-weight: 600;
    padding: 4px 8px;
    border-radius: 8px;
    font-size: 0.9rem;
  }
  .cylo-list-item {
    max-width: 800px;
    margin: 0 auto 1rem auto;
  }

  .btn-delete {
    background-color: #ffffff;
    color: #000000;
    border: none;
    padding: 0.5rem 0.8rem;
    border-radius: 8px;
    font-size: 1rem;
    cursor: pointer;
    transition: background-color 0.2s ease;
  }
  .btn-delete:hover {
    background-color: #ffcccc;
  }

  .cylo-loader {
    text-align: center;
    color: #999;
    font-size: 1.1rem;
    margin-top: 4rem;
  }

  .list-group-item {
    background-color: #fdfdfd;
    border: 1px solid #eee;
    border-radius: 10px;
    margin-bottom: 0.5rem;
  }

  h6.text-muted {
    margin-top: 1rem;
    font-size: 0.95rem;
    font-weight: bold;
    color: #999;
  }

  .comment {
    background: #f7f4ef;
    border-radius: 8px;
    padding: 0.75rem 1rem;
    margin-bottom: 0.5rem;
    font-size: 0.95rem;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
  }

  .comment-text {
    flex-grow: 1;
  }

  .comment button {
    margin-left: 1rem;
    font-size: 0.85rem;
    padding: 0.3rem 0.6rem;
    border-radius: 6px;
  }
</style>
