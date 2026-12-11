<script>
  import { Chart } from "chart.js/auto";
  import { onMount, tick } from "svelte";

  let today = $state(new Date());
  let currentMonth = $state(today.getMonth());
  let currentYear = $state(today.getFullYear());
  let moodChartCanvas = $state();
  let selectedDate = $state(null);

  // Demo data
  const day = "14";
  const cyclePhase = "OVULATION";
  const tipps = { tipps: [{ description: "Heute ist ein guter Tag für moderate Bewegung — dein Energielevel ist in der Eisprungphase oft am höchsten." }] };

  const demoMoodData = {};
  const demoPeriodStarts = [1];
  const demoPeriodDays = [1, 2, 3, 4, 5];

  // Generate some demo mood data for the chart
  const moodValues = [3, 4, 5, 4, 3, 2, 4, 6, 7, 7, 8, 7, 8, 9, 8, 7, 6, 5, 6, 7, 6, 5, 4, 5, 6, 7, 7, 8, 6, 5];
  for (let i = 0; i < moodValues.length; i++) {
    demoMoodData[i + 1] = moodValues[i];
  }

  const demoForumPosts = [
    { title: "Tipps gegen Krämpfe?", author: "luna23", date: "10.12.2026" },
    { title: "Lieblings-Tees in der Lutealphase", author: "mia_zen", date: "09.12.2026" },
    { title: "Sport während der Periode — ja oder nein?", author: "fitnessfee", date: "08.12.2026" },
  ];

  const demoFriends = [
    { nickname: "luna23", status: "Follikelphase" },
    { nickname: "mia_zen", status: "Lutealphase" },
  ];

  onMount(async () => {
    await tick();
    drawMoodChart();
  });

  function previousMonth() {
    if (currentMonth === 0) { currentMonth = 11; currentYear--; } else { currentMonth--; }
  }
  function nextMonth() {
    if (currentMonth === 11) { currentMonth = 0; currentYear++; } else { currentMonth++; }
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
      default: return "Unbekannt";
    }
  }

  function drawMoodChart() {
    if (!moodChartCanvas) return;
    const ctx = moodChartCanvas.getContext("2d");
    if (moodChartCanvas._chart) moodChartCanvas._chart.destroy();

    const labels = [];
    const data = [];
    const daysInMonth = getDaysInMonth(currentYear, currentMonth);
    for (let d = 1; d <= daysInMonth; d++) {
      labels.push("" + d);
      data.push(demoMoodData[d] || null);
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
          pointBackgroundColor: "#FF6B6B",
          pointRadius: 4,
          pointHoverRadius: 8,
          tension: 0.45,
          spanGaps: true,
        }],
      },
      options: {
        responsive: true,
        plugins: { legend: { display: false } },
        scales: {
          y: { min: 1, max: 10, ticks: { stepSize: 1, color: "#888" }, grid: { color: "rgba(120,120,120,0.06)" } },
          x: { ticks: { color: "#888", autoSkip: false, maxRotation: 0 }, grid: { color: "rgba(120,120,120,0.06)" } },
        },
      },
    });
  }
</script>

<div class="demo-banner">
  Demo-Ansicht — Daten sind exemplarisch
</div>

<div class="container">
  <div class="row g-6">
    <!-- COLUMN 1 -->
    <div class="col-lg-auto col-md-auto">
      <!-- Day/Phase Card -->
      <div class="card">
        <h1 class="h1 mb-2">Tag {day}</h1>
        <div class="h4 mb-3 text-muted">{phaseDisplayName(cyclePhase)}</div>
        <button class="btn btn-primary rounded-pill" disabled>
          Neue Periode starten
        </button>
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
                {i + 1 === today.getDate() && currentMonth === today.getMonth() ? 'calendar-day-current' : ''}
                {demoPeriodStarts.includes(i + 1) ? 'calendar-day-period-start' : ''}
                {demoPeriodDays.includes(i + 1) && !demoPeriodStarts.includes(i + 1) ? 'calendar-day-period-between' : ''}"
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
        <p>{tipps.tipps[0].description}</p>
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
          <div class="d-flex justify-content-between align-items-center mb-2">
            <span class="fw-medium">{friend.nickname}</span>
            <span class="badge bg-light text-muted">{friend.status}</span>
          </div>
        {/each}
      </div>

      <!-- Forum Card -->
      <div class="card">
        <h3 class="h4 mb-3">Forum</h3>
        {#each demoForumPosts as post}
          <div class="mb-2">
            <div class="fw-medium">{post.title}</div>
            <small class="text-muted">von {post.author} · {post.date}</small>
          </div>
        {/each}
      </div>
    </div>
  </div>
</div>

<style>
  .demo-banner {
    background: #9ead73;
    color: white;
    text-align: center;
    padding: 0.5rem;
    font-size: 0.85rem;
    font-weight: 500;
  }

  :root {
    --primary-color: #9ead73;
    --accent-color: #f3d7d8;
    --highlight-color: #d3e2f1;
    --secondary-color: #f3d7d8;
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
  }

  .calendar-day-current { background: var(--primary-color); color: white; }
  .calendar-day-period-start, .calendar-day-period-between { background: var(--accent-color); color: #333; }

  .btn-primary { background-color: var(--primary-color); color: white; border: none; }
  .btn-primary:hover { background-color: #819d5a; }

  .badge { border-radius: 1rem; padding: 0.3rem 0.8rem; font-size: 0.8rem; }
</style>
