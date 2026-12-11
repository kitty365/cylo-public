<script>
    import { user, isAuthenticated, jwt_token } from "../../store";
    import axios from "axios";
    import { onMount } from "svelte";
    import { writable, get } from "svelte/store";
    import { page } from "$app/stores";

    const previousCycles = writable([]);

    const status = writable("");
    const saving = writable(false);
    const saved = writable(false);
    const isFriend = writable(false); // friend ist man auch mit sich selbst
    const friend = writable(null);

    $: if ($user && $user.status !== undefined) {
        status.set($user.status);
    }

    // get userid from this page which is loaded with /profile?id=
    const urlParams = get(page).url.searchParams;
    const otherUserId = urlParams.get("id");
    const api_root = get(page).url.origin;

    onMount(async () => {
        if ($isAuthenticated) {
            if (!otherUserId) {
                // man will sein eigenes Profil sehen
                isFriend.set(true);

                await getAllCycles();
                await loadStatus();
            } else {
                await getFriend();
            }
        }
    });

    function formatPhase(phase) {
        if (!phase) return "";
        return phase.charAt(0) + phase.slice(1).toLowerCase();
    }

    async function getFriend() {
        try {
            const token = get(jwt_token);
            const response = await axios.get(
                api_root +
                    `/api/user/getFriend?id=${encodeURIComponent(otherUserId)}`,
                {
                    headers: { Authorization: `Bearer ${token}` },
                },
            );

            // set friend when there is not a null response
            if (response.data) {
                isFriend.set(true);
                friend.set(response.data);
            } else {
                isFriend.set(false);
            }
        } catch (error) {
            console.error(error);
        }
    }

    async function unfollow() {
        try {
            const token = get(jwt_token);
            await axios.post(
                `/api/user/unfollow/${encodeURIComponent(otherUserId)}`,
                null,
                {
                    headers: { Authorization: `Bearer ${token}` },
                },
            );
            // redirect to friends page
            window.location.href = "/friends";
        } catch (error) {
            console.error(error);
        }
    }

    async function getAllCycles() {
        try {
            const token = get(jwt_token);
            const response = await axios.get(api_root + `/api/user/allcycles`, {
                headers: { Authorization: `Bearer ${token}` },
            });
            previousCycles.set(response.data);
        } catch (error) {
            console.error(error);
        }
    }

    async function saveStatus() {
        saving.set(true);
        try {
            const token = get(jwt_token);

            const response = await axios.post(
                api_root + `/api/user/status`,
                { status: get(status) },
                {
                    headers: { Authorization: `Bearer ${token}` },
                },
            );

            saved.set(true);
            setTimeout(() => saved.set(false), 2000);
        } catch (e) {
            alert("Fehler beim Speichern");
        } finally {
            saving.set(false);
        }
    }

    async function loadStatus() {
        try {
            const token = get(jwt_token);

            const response = await axios.get(api_root + `/api/user/status`, {
                headers: { Authorization: `Bearer ${token}` },
            });
            status.set(response.data);

            setTimeout(() => saved.set(false), 2000);
        } catch (e) {
            alert("Fehler beim Laden des Status");
        } finally {
            saving.set(false);
        }
    }

    function calcCycleEnd(startDate, cycleLength) {
        const start = new Date(startDate);
        const end = new Date(start);
        end.setDate(start.getDate() + cycleLength - 1); // korrektes Ende

        const day = String(end.getDate()).padStart(2, "0");
        const month = String(end.getMonth() + 1).padStart(2, "0");
        const year = end.getFullYear();
        return `${day}-${month}-${year}`;
    }

    function formatDate(dateStr) {
        const date = new Date(dateStr);
        const day = String(date.getDate()).padStart(2, "0");
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const year = date.getFullYear();
        return `${day}-${month}-${year}`;
    }

    function calcLongestMenstruationWithoutInterruption(cycle) {
        // use cycle.logs with log.cyclePhase === "MENSTRUATION"
        let longest = 0;
        let current = 0;

        for (const log of cycle.logs) {
            if (log.cyclePhase === "MENSTRUATION") {
                current++;
            } else {
                longest = Math.max(longest, current);
                current = 0;
            }
        }

        return Math.max(longest, current);
    }

    friend.subscribe((f) => {
        console.log("[friend.subscribe] updated friend value:", f);
        if (f) {
            console.log("[friend.subscribe] cyclePhase:", f.cyclePhase);
        }
    });
</script>

{#if $isAuthenticated}
    {#if $isFriend}
        <div class="profile-wrapper">
            <div class="profile-header">
                <img
                    class="profile-avatar"
                    src="https://api.dicebear.com/7.x/initials/svg?seed={$friend
                        ? $friend.nickname
                        : $user.nickname}&backgroundColor=fbd9e5"
                    alt="Profilbild"
                />
                <div class="profile-meta">
                    <h2 class="nickname">
                        {$friend ? $friend.nickname : $user.nickname}
                    </h2>
                    {#if otherUserId}
                        {#if $friend}
                            <div class="profile-details">
                                <p>Status: {$friend.status}</p>
                                <p>Zykluslänge: {$friend.cycleLength} Tage</p>
                                <p>Phase: {formatPhase($friend.cyclePhase)}</p>
                            </div>

                            <button class="btn unfollow" on:click={unfollow}
                                >Entfreunden</button
                            >
                        {:else}
                            <p>Profil konnte nicht geladen werden.</p>
                        {/if}
                    {:else}
                        <p>{$user.given_name} {$user.family_name}</p>
                        <p class="muted">{$user.email}</p>

                        {#if $user.user_roles?.includes("admin")}
                            <p>Rolle: Admin</p>
                        {/if}
                    {/if}
                </div>
            </div>

            {#if !otherUserId}
                <div class="status-box">
                    <label for="status">Gedanken oder Status</label>
                    <textarea
                        id="status"
                        bind:value={$status}
                        placeholder="Was möchtest du heute festhalten?"
                    ></textarea>
                    <button on:click={saveStatus} disabled={$saving}>
                        {#if $saving}Speichert...{:else}Status speichern{/if}
                    </button>
                    {#if $saved}<p class="saved">Gespeichert</p>{/if}
                </div>

                <div class="cycle-history">
                    <h3>Vergangene Zyklen</h3>
                    {#if $previousCycles.length > 0}
                        <div class="cycle-list">
                            {#each $previousCycles.filter((c) => c.cycleState === "COMPLETED") as cycle}
                                <div class="cycle-card">
                                    <p>
                                        <strong>{cycle.cycleLength} Tage</strong
                                        >: {formatDate(cycle.startDate)} – {calcCycleEnd(
                                            cycle.startDate,
                                            cycle.cycleLength,
                                        )}
                                    </p>
                                    <p class="muted">
                                        {calcLongestMenstruationWithoutInterruption(
                                            cycle,
                                        )} Tage Menstruation
                                    </p>
                                </div>
                            {/each}
                        </div>
                    {:else}
                        <p class="muted">Noch keine Zyklen vorhanden.</p>
                    {/if}
                </div>
            {/if}
        </div>
    {/if}
{:else}
    <p class="muted">Du bist nicht eingeloggt.</p>
{/if}

<style>
    .profile-wrapper {
        max-width: 960px;
        margin: 4rem auto;
        padding: 3.5rem 3rem;
        background: #fffdfa;
        border-radius: 2rem;
        box-shadow: 0 12px 36px rgba(0, 0, 0, 0.05);
        font-family: "Inter", sans-serif;
        line-height: 1.6;
    }

    .profile-header {
        display: flex;
        align-items: center;
        gap: 2.5rem;
        margin-bottom: 3.5rem;
        flex-wrap: wrap;
    }

    .profile-avatar {
        width: 130px;
        height: 130px;
        border-radius: 50%;
        border: 4px solid #fbd9e5;
        background: #fff;
        object-fit: cover;
        box-shadow: 0 4px 14px rgba(0, 0, 0, 0.06);
    }

    .profile-meta h2 {
        font-size: 2.4rem;
        font-weight: 700;
        margin: 0;
        color: #2e2e2e;
    }

    .profile-meta p {
        font-size: 1.15rem;
        margin: 0.4rem 0;
        color: #666;
    }

    .profile-details p {
        font-size: 1.1rem;
        margin: 0.2rem 0;
        color: #444;
    }

    .btn.unfollow {
        margin-top: 1.2rem;
        background: none;
        color: #d26c6c;
        border: 1px solid #d26c6c;
        border-radius: 999px;
        padding: 0.5rem 1.4rem;
        font-weight: 500;
        font-size: 1rem;
        cursor: pointer;
        transition: all 0.3s ease;
    }

    .btn.unfollow:hover {
        background-color: #ffeaea;
    }

    .status-box {
        margin-bottom: 4rem;
    }

    .status-box label {
        display: block;
        font-weight: 500;
        font-size: 1.2rem;
        margin-bottom: 0.8rem;
        color: #444;
    }

    .status-box textarea {
        width: 100%;
        padding: 1.2rem;
        border-radius: 1.2rem;
        border: 1px solid #e3e3e3;
        background: #f8f6f3;
        resize: vertical;
        min-height: 120px;
        font-size: 1.05rem;
        color: #333;
    }

    .status-box button {
        margin-top: 1rem;
        background: #7c9c8d;
        color: white;
        padding: 0.7rem 1.6rem;
        border: none;
        border-radius: 999px;
        font-size: 1.05rem;
        font-weight: 600;
        cursor: pointer;
        transition: background-color 0.3s ease;
    }

    .status-box button:hover {
        background: #6b8577;
    }

    .saved {
        margin-top: 0.6rem;
        color: #7c9c8d;
        font-size: 1rem;
    }

    .cycle-history {
        margin-top: 3rem;
    }

    .cycle-history h3 {
        font-size: 1.8rem;
        margin-bottom: 1.5rem;
        color: #2c2c2c;
    }

    .cycle-list {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
        gap: 2rem;
    }

    .cycle-card {
        background: #fff5f8;
        border-left: 6px solid #fbd9e5;
        padding: 1.5rem 1.8rem;
        border-radius: 1.6rem;
        box-shadow: 0 4px 14px rgba(0, 0, 0, 0.03);
        font-size: 1.15rem;
        color: #444;
        transition: transform 0.2s ease;
    }

    .cycle-card:hover {
        transform: translateY(-3px);
    }

    .cycle-card p {
        margin: 0.5rem 0;
    }

    .muted {
        color: #999;
        font-size: 1rem;
    }

    .profile-meta button {
        background: #fbd9e5;
        color: #7c9c8d;
        padding: 0.6rem 1.3rem;
        border: none;
        border-radius: 999px;
        font-weight: 600;
        cursor: pointer;
        transition: background-color 0.3s ease;
    }

    .profile-meta button:hover {
        background-color: #f8cbdc;
    }
</style>
