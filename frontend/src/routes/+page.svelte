<script>
  import { Chart } from "chart.js/auto";
  import { onMount, tick } from "svelte";

  let today = $state(new Date());
  let currentMonth = $state(today.getMonth());
  let currentYear = $state(today.getFullYear());
  let moodChartCanvas = $state();
  let selectedDate = $state(null);
  let selectedDateForNewCycle = $state(null);
  let showStartDateInput = $state(false);
  let startDate = $state("");
  let periodCheckbox = $state(false);
  let isSaving = $state(false);
  let mood = $state([]);
  let thoughts = $state("");
  let wasActive = $state(false);
  let activity = $state("");
  let energyLevel = $state("");

  // Demo state (mutable)
  let periodStarts = $state([1]);
  let periodDays = $state([1, 2, 3, 4, 5]);
  let logData = $state({});

  // Pre-fill demo log data
  const moodOptions = ["HAPPY", "RELAXED", "TIRED", "SAD", "STRESSED", "EXCITED", "MOODY", "ANGRY", "LAZY", "IDK"];
  const demoMoods = {
    1: ["TIRED", "MOODY"], 2: ["TIRED"], 3: ["SAD", "TIRED"], 4: ["MOODY"], 5: ["RELAXED"],
    6: ["RELAXED"], 7: ["HAPPY"], 8: ["HAPPY", "EXCITED"], 9: ["EXCITED"], 10: ["HAPPY"],
    11: ["HAPPY", "RELAXED"], 12: ["RELAXED"], 13: ["EXCITED"], 14: ["EXCITED", "HAPPY"],
  };

  const moodColors = {
    ANGRY: "#FF6B6B", STRESSED: "#FF9B85", SAD: "#A0C4FF", MOODY: "#D4A5A5",
    IDK: "#D9D9D9", TIRED: "#B8B8B8", LAZY: "#F4E1D2", RELAXED: "#B7F0A7",
    HAPPY: "#FFEB8A", EXCITED: "#FFC3A0",
  };

  const moodValueMap = {
    ANGRY: 2, STRESSED: 3, SAD: 3, MOODY: 4, IDK: 5,
    TIRED: 4, LAZY: 4, RELAXED: 7, HAPPY: 8, EXCITED: 9,
  };

  // Demo data
  let day = $state("14");
  let cyclePhase = $state("OVULATION");
  let tipps = $state("Heute ist ein guter Tag für moderate Bewegung — dein Energielevel ist in der Eisprungphase oft am höchsten. Nutze die Energie!");

  const demoForumPosts = [
    { title: "Tipps gegen Krämpfe?", author: "luna23", date: "10.12.2026" },
    { title: "Lieblings-Tees in der Lutealphase", author: "mia_zen", date: "09.12.2026" },
    { title: "Sport während der Periode — ja oder nein?", author: "fitnessfee", date: "08.12.2026" },
  ];

  const demoFriends = [
    { nickname: "luna23", status: "Follikelphase", phase: "FOLLICULAR" },
    { nickname: "mia_zen", status: "Lutealphase", phase: "LUTEAL" },
    { nickname: "fitnessfee", status: "Eisprung", phase: "OVULATION" },
  ];

  const toasts = $state([]);

  function showToast(message, type = "info") {
    toasts.push({ id: Date.now(), message, type });
    setTimeout(() => { toasts.shift(); }, 3000);
  }

  onMount(async () => {
    await tick();
    drawMoodChart();
  });

  function previousMonth() {
    if (currentMonth === 0) { currentMonth = 11; currentYear--; } else { currentMonth--; }
    drawMoodChart();
  }
  function nextMonth() {
    if (currentMonth === 11) { currentMonth = 0; currentYear++; } else { currentMonth++; }
    drawMoodChart();
  }
  function getDaysInMonth(year, month) { return new Date(year, month + 1, 0).getDate(); }
  function getStartDay(year, month) { return new Date(year, month, 1).getDay(); }
  function monthName(i) {
    return ["Januar","Februar","März","April","Mai","Juni","Juli","August","September","Oktober","November","Dezember"][i];
  }
  function phaseDisplayName(phase) {
    switch(phase) {
      case "MENSTRUATION": return "Menstruation";
      case "FOLLICULAR": return "Follikelphase";
      case "OVULATION": return "Eisprung";
      case "LUTEAL": return "Lutealphase";
      case "IDK": return "Unbekannt";
      default: return phase || "";
    }
  }
  function phaseColor(phase) {
    switch(phase) {
      case "MENSTRUATION": return "#ff7da6";
      case "FOLLICULAR": return "#a0c4ff";
      case "OVULATION": return "#b5ead7";
      case "LUTEAL": return "#ffc6ff";
      default: return "#ffe8f0";
    }
  }

  function moodValue(moods) {
    if (!moods || moods.length === 0) return null;
    let sum = 0;
    for (const m of moods) { sum += (moodValueMap[m] || 5); }
    return sum / moods.length;
  }

  function openLogModal(date) {
    if (date > new Date()) return;
    const key = formatDateKey(date);
    const existing = logData[key];
    if (existing) {
      mood = [...(existing.moods || [])];
      thoughts = existing.thoughts || "";
      wasActive = existing.wasActive || false;
      activity = existing.activity || "";
      energyLevel = existing.energyLevel || "";
      periodCheckbox = existing.isPeriod || false;
    } else {
      // Check if this day has pre-filled demo moods
      const d = date.getDate();
      if (date.getMonth() === today.getMonth() && date.getFullYear() === today.getFullYear() && demoMoods[d]) {
        mood = [...demoMoods[d]];
      } else {
        mood = [];
      }
      thoughts = "";
      wasActive = false;
      activity = "";
      energyLevel = "";
      periodCheckbox = periodDays.includes(date.getDate()) || periodStarts.includes(date.getDate());
    }
    selectedDate = date;
  }

  function formatDateKey(date) {
    return `${date.getFullYear()}-${date.getMonth()+1}-${date.getDate()}`;
  }

  function saveLog() {
    isSaving = true;
    const key = formatDateKey(selectedDate);
    logData[key] = {
      moods: [...mood],
      thoughts,
      wasActive,
      activity,
      energyLevel,
      isPeriod: periodCheckbox,
    };

    const d = selectedDate.getDate();
    if (periodCheckbox) {
      if (!periodDays.includes(d)) periodDays = [...periodDays, d];
    } else {
      periodDays = periodDays.filter(x => x !== d);
      periodStarts = periodStarts.filter(x => x !== d);
    }

    showToast("Log gespeichert!", "success");
    selectedDate = null;
    isSaving = false;
    tick().then(() => drawMoodChart());
  }

  function toggleMood(m) {
    if (mood.includes(m)) {
      mood = mood.filter(x => x !== m);
    } else {
      mood = [...mood, m];
    }
  }

  function createNewCycle() {
    if (!selectedDateForNewCycle) return;
    const d = selectedDateForNewCycle.getDate();
    if (!periodStarts.includes(d)) periodStarts = [...periodStarts, d];
    if (!periodDays.includes(d)) periodDays = [...periodDays, d];
    showToast("Neuer Zyklus gestartet!", "success");
    selectedDateForNewCycle = null;
  }

  function drawMoodChart() {
    if (!moodChartCanvas) return;
    const ctx = moodChartCanvas.getContext("2d");
    if (moodChartCanvas._chart) moodChartCanvas._chart.destroy();

    const labels = [];
    const data = [];
    const pointColors = [];
    const daysInMonth = getDaysInMonth(currentYear, currentMonth);
    const isCurrentMonth = currentMonth === today.getMonth() && currentYear === today.getFullYear();

    for (let d = 1; d <= daysInMonth; d++) {
      labels.push("" + d);
      const key = `${currentYear}-${currentMonth+1}-${d}`;
      const saved = logData[key];
      let moods;
      if (saved) {
        moods = saved.moods;
      } else if (isCurrentMonth && demoMoods[d]) {
        moods = demoMoods[d];
      } else {
        moods = null;
      }
      const val = moods ? moodValue(moods) : null;
      data.push(val);
      const mainMood = moods && moods.length > 0 ? moods[0] : "IDK";
      pointColors.push(moodColors[mainMood] || "#D9D9D9");
    }

    moodChartCanvas._chart = new Chart(ctx, {
      type: "line",
      data: {
        labels,
        datasets: [{
          label: "Stimmung",
          data,
          fill: true,
          backgroundColor: "rgba(255, 125, 166, 0.08)",
          borderWidth: 2.5,
          borderColor: "#FF6B6B",
          pointBackgroundColor: pointColors,
          pointBorderColor: pointColors,
          pointRadius: 5,
          pointHoverRadius: 9,
          tension: 0.45,
          spanGaps: true,
        }],
      },
      options: {
        responsive: true,
        plugins: {
          legend: { display: true, labels: { color: "#24292f", font: { size: 14, weight: "bold" }, usePointStyle: true, padding: 20 } },
          tooltip: {
            backgroundColor: "#fff", titleColor: "#FF6B6B", bodyColor: "#222",
            borderColor: "#FF6B6B", borderWidth: 1, padding: 10,
            callbacks: {
              label: function(context) {
                const d = context.dataIndex + 1;
                const key = `${currentYear}-${currentMonth+1}-${d}`;
                const saved = logData[key];
                const isCurrentMonth = currentMonth === today.getMonth() && currentYear === today.getFullYear();
                let moods = saved?.moods || (isCurrentMonth && demoMoods[d]) || [];
                return moods.length ? " " + moods.map(m => m.charAt(0) + m.slice(1).toLowerCase()).join(", ") : " Kein Log";
              }
            }
          }
        },
        scales: {
          y: { min: 1, max: 10, ticks: { stepSize: 1, color: "#888" }, grid: { color: "rgba(120,120,120,0.06)" } },
          x: { ticks: { color: "#888", autoSkip: false, maxRotation: 0 }, grid: { color: "rgba(120,120,120,0.06)" } },
        },
      },
    });
  }
</script>

{#each toasts as toast (toast.id)}
  <div class="alert alert-{toast.type} position-fixed top-0 end-0 m-3 shadow" style="z-index:9999;">
    {toast.message}
  </div>
{/each}

<div class="demo-banner">
  <span class="demo-dot"></span> Demo-Modus — alle Funktionen sind interaktiv, Daten werden lokal gespeichert
</div>

<div class="container">
  <div class="row g-6">
    <!-- COLUMN 1 -->
    <div class="col-lg-auto col-md-auto">
      <!-- Day/Phase Card -->
      <div class="card">
        <h1 class="h1 mb-2">Tag {day}</h1>
        <div class="h4 mb-3" style="color: {phaseColor(cyclePhase)}">{phaseDisplayName(cyclePhase)}</div>
        {#if !showStartDateInput}
          <button class="btn btn-primary rounded-pill" on:click={() => (showStartDateInput = true)}>
            Neue Periode starten
          </button>
        {:else}
          <div class="d-flex gap-3 justify-content-center mt-3">
            <input type="date" class="form-control rounded-pill" bind:value={startDate} />
            <button class="btn btn-success rounded-pill" on:click={() => {
              if (startDate) {
                const d = new Date(startDate);
                const day = d.getDate();
                if (!periodStarts.includes(day)) periodStarts = [...periodStarts, day];
                if (!periodDays.includes(day)) periodDays = [...periodDays, day];
                showToast("Neuer Zyklus gestartet!", "success");
                showStartDateInput = false;
              }
            }}>Bestätigen</button>
          </div>
        {/if}
      </div>

      <!-- Calendar Card -->
      <div class="calendar-card">
        <div class="d-flex justify-content-between align-items-center mb-4">
          <button class="btn btn-light rounded-circle" on:click={previousMonth}>&larr;</button>
          <h3 class="h4 mb-0">{monthName(currentMonth)} {currentYear}</h3>
          <button class="btn btn-light rounded-circle" on:click={nextMonth}>&rarr;</button>
        </div>
        <div class="calendar-grid fade-in">
          {#each Array(getStartDay(currentYear, currentMonth)).fill(0) as _}
            <div class="calendar-day empty"></div>
          {/each}
          {#each Array(getDaysInMonth(currentYear, currentMonth)) as _, i}
            <div
              class="calendar-day
                {i + 1 === today.getDate() && currentMonth === today.getMonth() && currentYear === today.getFullYear() ? 'calendar-day-current' : ''}
                {periodStarts.includes(i + 1) && currentMonth === today.getMonth() ? 'calendar-day-period-start' : ''}
                {periodDays.includes(i + 1) && !periodStarts.includes(i + 1) && currentMonth === today.getMonth() ? 'calendar-day-period-between' : ''}"
              on:click={() => openLogModal(new Date(currentYear, currentMonth, i + 1))}
            >
              {i + 1}
            </div>
          {/each}
        </div>
      </div>
    </div>

    <!-- COLUMN 2 -->
    <div class="col-lg-auto col-md-auto">
      <!-- Tip of the Day -->
      <div class="card">
        <h3 class="h4 mb-3">Tipp des Tages</h3>
        <p>{tipps}</p>
      </div>

      <!-- Mood Chart -->
      <div class="card">
        <h3 class="h4 mb-3">Monats-Stimmung</h3>
        <canvas bind:this={moodChartCanvas} height="280" width="400"></canvas>
      </div>
    </div>

    <!-- COLUMN 3 -->
    <div class="col-lg-auto col-md-auto">
      <!-- Friends Card -->
      <div class="card">
        <h3 class="h4 mb-3">Freunde</h3>
        {#each demoFriends as friend}
          <div class="friend-row">
            <div class="friend-avatar" style="background: {phaseColor(friend.phase)}">{friend.nickname.charAt(0).toUpperCase()}</div>
            <div>
              <div class="fw-medium">{friend.nickname}</div>
              <small style="color: {phaseColor(friend.phase)}">{friend.status}</small>
            </div>
          </div>
        {/each}
      </div>

      <!-- Forum Card -->
      <div class="card">
        <h3 class="h4 mb-3">Forum</h3>
        {#each demoForumPosts as post}
          <div class="forum-post">
            <div class="fw-medium">{post.title}</div>
            <small class="text-muted">von {post.author} · {post.date}</small>
          </div>
        {/each}
      </div>
    </div>
  </div>
</div>

<!-- LOG MODAL -->
{#if selectedDate}
  <div class="modal-backdrop-blur">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content p-4 rounded-4">
        <h2 class="h4 mb-4 text-center">
          Log für {selectedDate.toLocaleDateString("de-CH")}
        </h2>

        <div class="form-check mb-3">
          <input class="form-check-input" type="checkbox" id="periodCheckbox" bind:checked={periodCheckbox} />
          <label class="form-check-label" for="periodCheckbox">Hatte Periode</label>
        </div>

        <div class="mb-3 text-start">
          <label for="energySlider" class="form-label">
            Energielevel: {energyLevel === "" ? "–" : energyLevel}
          </label>
          <input type="range" class="form-range" id="energySlider" min="0" max="10" step="1" bind:value={energyLevel} />
        </div>

        <div class="mood-selection">
          {#each moodOptions as moodOption}
            <div
              class="mood-badge {mood.includes(moodOption) ? 'selected' : ''}"
              on:click={() => toggleMood(moodOption)}
              style="{mood.includes(moodOption) ? `background: ${moodColors[moodOption]}; color: #333;` : ''}"
            >
              {moodOption.charAt(0) + moodOption.slice(1).toLowerCase()}
            </div>
          {/each}
        </div>

        <div class="input-group-custom mb-3">
          <input type="text" class="form-control rounded-pill" placeholder="Sport oder Aktivität..." bind:value={activity} />
          <textarea class="form-control rounded-4 mt-2" rows="3" placeholder="Gedanken..." bind:value={thoughts}></textarea>
        </div>

        <div class="form-check text-start mb-3">
          <input class="form-check-input" type="checkbox" bind:checked={wasActive} id="activeCheckbox" />
          <label class="form-check-label" for="activeCheckbox">Aktiv gewesen</label>
        </div>

        {#if !isSaving}
          <div class="d-flex gap-3 justify-content-between mt-3">
            <button class="btn btn-success w-50 rounded-pill" on:click={saveLog}>Speichern</button>
            <button class="btn btn-secondary w-50 rounded-pill" on:click={() => (selectedDate = null)}>Abbrechen</button>
          </div>
        {:else}
          <p class="text-center text-muted mt-3">Wird gespeichert...</p>
        {/if}
      </div>
    </div>
  </div>
{:else if selectedDateForNewCycle}
  <div class="modal-backdrop-blur">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content p-4 rounded-4">
        <h2 class="h4 mb-4 text-center">Neuen Zyklus starten</h2>
        <p>Willst du am <b>{selectedDateForNewCycle.toLocaleDateString("de-CH")}</b> einen neuen Zyklus starten?</p>
        <button class="btn btn-success w-100 rounded-pill mt-3" on:click={createNewCycle}>Neuen Zyklus starten</button>
        <button class="btn btn-secondary w-100 rounded-pill mt-2" on:click={() => (selectedDateForNewCycle = null)}>Abbrechen</button>
      </div>
    </div>
  </div>
{/if}

<style>
  .demo-banner {
    background: linear-gradient(135deg, #9ead73, #7c9c8d);
    color: white;
    text-align: center;
    padding: 0.6rem 1rem;
    font-size: 0.85rem;
    font-weight: 500;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.5rem;
    letter-spacing: 0.02em;
  }
  .demo-dot {
    width: 8px; height: 8px;
    background: #fff;
    border-radius: 50%;
    display: inline-block;
    animation: pulse 2s ease-in-out infinite;
  }
  @keyframes pulse {
    0%, 100% { opacity: 1; transform: scale(1); }
    50% { opacity: 0.5; transform: scale(0.8); }
  }

  :root {
    --primary-color: #9ead73;
    --accent-color: #f3d7d8;
    --highlight-color: #d3e2f1;
    --secondary-color: #f3d7d8;
    --checkbox-color: #9ead73;
  }

  .container { max-width: 1400px; margin: auto; padding: 0 1.5rem; }

  .card, .calendar-card {
    background: #ffffff;
    border-radius: 1.5rem;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
    padding: 1.8rem;
    min-height: 200px;
    display: flex;
    flex-direction: column;
    transition: 0.25s ease-in-out;
    margin-bottom: 2rem;
    border: 1px solid #e9e9e9;
  }

  .calendar-grid {
    display: grid;
    grid-template-columns: repeat(7, 1fr);
    gap: 0.4rem;
  }

  .calendar-day {
    display: flex; align-items: center; justify-content: center;
    font-weight: 500; font-size: 1rem;
    background: #f6f3f0; border-radius: 50%;
    width: 44px; height: 44px;
    transition: 0.2s ease;
    cursor: pointer;
  }
  .calendar-day:hover { background: #ece7e3; transform: scale(1.1); }
  .calendar-day.empty { cursor: default; background: transparent; }
  .calendar-day.empty:hover { transform: none; }
  .calendar-day-current { background: var(--primary-color); color: white; }
  .calendar-day-current:hover { background: #819d5a; }
  .calendar-day-period-start, .calendar-day-period-between { background: var(--accent-color); color: #333; }

  .modal-backdrop-blur {
    position: fixed; inset: 0; z-index: 1050;
    display: flex; align-items: center; justify-content: center;
    backdrop-filter: blur(10px); -webkit-backdrop-filter: blur(10px);
    background-color: rgba(255, 255, 255, 0.3);
  }
  .modal-dialog { max-width: 420px; width: 90%; margin: auto; }
  .modal-content {
    background: #fff; padding: 1.5rem; border-radius: 1rem;
    box-shadow: 0 4px 24px rgba(0, 0, 0, 0.05); color: #222;
  }

  .mood-selection { display: flex; flex-wrap: wrap; gap: 0.7rem; justify-content: center; margin-bottom: 1.2rem; }
  .mood-badge {
    background: var(--highlight-color); padding: 0.5rem 1rem; border-radius: 2rem;
    font-weight: 500; font-size: 0.95rem; border: 1px solid transparent;
    transition: 0.2s ease-in-out; user-select: none; cursor: pointer;
  }
  .mood-badge:hover { background-color: var(--accent-color); }
  .mood-badge.selected { font-weight: 600; border-color: rgba(0,0,0,0.1); }

  .input-group-custom { display: flex; flex-direction: column; gap: 1rem; }

  .form-check { display: flex; align-items: center; gap: 0.6rem; }
  .form-check-input:checked { background-color: var(--checkbox-color); border-color: var(--checkbox-color); }

  .form-range { -webkit-appearance: none; appearance: none; width: 100%; height: 3px; background: #e6e8eb; border-radius: 2px; margin-top: 0.4rem; }
  .form-range::-webkit-slider-thumb {
    -webkit-appearance: none; height: 20px; width: 20px;
    background: var(--primary-color); border: 2px solid white;
    border-radius: 50%; transform: translateY(-30%); cursor: pointer;
  }

  .btn-success { background-color: var(--primary-color); color: white; border: none; }
  .btn-success:hover { background-color: #819d5a; }
  .btn-secondary { background-color: var(--accent-color); color: #333; border: none; }
  .btn-secondary:hover { background-color: #eacbcc; }
  .btn-primary { background-color: var(--primary-color); color: white; border: none; }
  .btn-primary:hover { background-color: #819d5a; }

  .friend-row {
    display: flex; align-items: center; gap: 0.8rem;
    padding: 0.5rem 0; border-bottom: 1px solid #f0f0f0;
  }
  .friend-row:last-child { border-bottom: none; }
  .friend-avatar {
    width: 36px; height: 36px; border-radius: 50%;
    display: flex; align-items: center; justify-content: center;
    color: white; font-weight: 700; font-size: 0.9rem;
  }

  .forum-post {
    padding: 0.6rem 0;
    border-bottom: 1px solid #f0f0f0;
  }
  .forum-post:last-child { border-bottom: none; }

  .alert-success { background: #d4edda; color: #155724; border: 1px solid #c3e6cb; }
  .alert-warning { background: #fff3cd; color: #856404; border: 1px solid #ffeeba; }
  .alert-error { background: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; }

  @keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
  .fade-in { animation: fadeIn 0.3s ease-in-out; }
</style>
