<script>
  import "./styles.css";
  import { isAuthenticated, user } from "../store";
  import auth from "../auth.service";
</script>

<nav class="navbar navbar-expand-lg bg-light shadow-sm">
  <div class="container-fluid">
    <a class="navbar-brand fw-bold" href="/">Cylo</a>
    <button
      class="navbar-toggler"
      type="button"
      data-bs-toggle="collapse"
      data-bs-target="#navbarNav"
      aria-controls="navbarNav"
      aria-expanded="false"
      aria-label="Toggle navigation"
    >
      <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="navbarNav">
      <ul class="navbar-nav me-auto mb-2 mb-lg-0">
        {#if $isAuthenticated && $user.user_roles && $user.user_roles?.includes("user")}
          <li class="nav-item">
            <a class="nav-link" href="/tipps">Tipps</a>
          </li>
          <li class="nav-item">
            <a class="nav-link" href="/forum">Forum</a>
          </li>
          <li class="nav-item">
            <a class="nav-link" href="/profile">Profil</a>
          </li>
          <li class="nav-item">
            <a class="nav-link" href="/friends">friends</a>
          </li>
        {/if}
        
      </ul>

      

      <div class="d-flex align-items-center">
        {#if $isAuthenticated}
          <span class="navbar-text me-3" >Schön bist du da, {$user.nickname}! 🌱</span>
          <button
            type="button"
            class="btn btn-outline-danger"
            on:click={auth.logout}
          >
            Logout
          </button>
        {:else}
          <a href="/login" class="btn btn-primary">Login</a>
        {/if}
      </div>
    </div>
  </div>
</nav>

<div class="container mt-4">
  <slot />
</div>
