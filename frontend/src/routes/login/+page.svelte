<script>
  import { isAuthenticated, user } from "../../store";
  import auth from "../../auth.service";
  import { goto } from "$app/navigation";
  import { tick } from "svelte";

  let username = $state("");
  let password = $state("");
  let loginForm = $state();

  function loginWithUsernameAndPassword(event) {
    event.preventDefault();
    if (loginForm.checkValidity()) {
      auth.login(username, password);
    }
    loginForm.classList.add("was-validated");
  }

  $effect(() => {
    if ($isAuthenticated) {
      tick().then(() => {
        const roles = $user?.user_roles || [];

        if (roles.includes("admin")) {
          goto("/admin");
        } else if (roles.includes("user")) {
          goto("/");
        }
      });
    }
  });
</script>

{#if $isAuthenticated}
  <div class="container text-center mt-5">
    <h2 class="fw-bold">Du bist bereits eingeloggt</h2>
    <p class="text-muted">
      Zurück zur <a href="/">Startseite</a> oder zu deinem
      <a href="/profile">Profil</a>.
    </p>
  </div>
{:else}
  <div class="container mt-5">
    <div class="row justify-content-center">
      <div class="col-md-6">
        <div class="card shadow-sm">
          <div class="card-header text-center bg-light">
            <h4 class="mb-0">Login bei Cylo</h4>
          </div>
          <div class="card-body">
            <form
              on:submit={loginWithUsernameAndPassword}
              bind:this={loginForm}
              class="needs-validation"
              novalidate
            >
              <div class="mb-3">
                <label for="username" class="form-label">E-Mail-Adresse</label>
                <input
                  bind:value={username}
                  type="email"
                  class="form-control"
                  id="username"
                  required
                />
                <div class="invalid-feedback">
                  Bitte gib deine E-Mail-Adresse ein.
                </div>
              </div>

              <div class="mb-3">
                <label for="password" class="form-label">Passwort</label>
                <input
                  bind:value={password}
                  type="password"
                  class="form-control"
                  id="password"
                  required
                />
                <div class="invalid-feedback">Bitte gib dein Passwort ein.</div>
              </div>

              <div class="d-flex justify-content-between align-items-center">
                <button type="submit" class="btn btn-primary">Login</button>
                <a href="/signup">Noch kein Account?</a>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
{/if}
