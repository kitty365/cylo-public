<script>
  import { goto } from "$app/navigation";
  import { page } from "$app/stores";
  import axios from "axios";
  import { Chart } from "chart.js/auto";
  import { onMount, tick } from "svelte";
  import { get, writable } from "svelte/store";
  import auth from "../auth.service";
  import { isAuthenticated, jwt_token, user } from "../store";

  let email = $state("");
  let password = $state("");
  let signupForm = $state();
  let loginForm = $state();
  let username = $state("");
  let startDate = $state("");
  let showStartDateInput = $state(false);
  let selectedDate = $state(null);
  let mood = $state([]);
  let thoughts = $state("");
  let wasActive = $state(false);
  let activity = $state("");
  let moodData = $state({});
  let moodChartCanvas = $state();
  let today = $state(new Date());
  let currentMonth = $state(today.getMonth());
  let currentYear = $state(today.getFullYear());
  let day = $state("0");
  let cyclePhase = $state("");
  let loadingDayInfo = $state(1);
  let cycleId = $state("");
  let moodCategoryData = $state({});
  let startOfPeriod = $state([]);
  let periodInCycle = $state([]);
  let periodCheckbox = $state(false);
  let isSaving = $state(false);
  let selectedDateForNewCycle = $state(null);
  let tipps = $state(null);
  let loading = $state(true);
  let energyLevel = $state("");
  let forumPosts = [];
let friends = [];

  const api_root = get(page).url.origin;
  const toasts = writable([]);

  function showToast(message, type = "info") {
    toasts.update((all) => [...all, { id: Date.now(), message, type }]);
    setTimeout(() => {
      toasts.update((all) => all.slice(1));
    }, 3000);
  }


async function loadForumPosts() {
  try {
    const token = get(jwt_token);
    const response = await axios.get(api_root + "/api/forum/posts", {
      headers: { Authorization: `Bearer ${token}` },
    });
    forumPosts = response.data.slice(0, 3); // z.B. nur die letzten 3
  } catch (error) {
    console.error("Forum-Posts konnten nicht geladen werden:", error);
  }
}

async function loadFriends() {
  try {
    const token = get(jwt_token);
    const response = await axios.get(api_root + "/api/user/friends", {
      headers: { Authorization: `Bearer ${token}` },
    });
    friends = response.data;
  } catch (error) {
    console.error("Freunde konnten nicht geladen werden:", error);
  }
}

  onMount(() => {
    console.log("Mounting funktioniert");
    isAuthenticated.subscribe(async (auth) => {
      console.log("🔑 isAuthenticated =", auth);
      if (auth) {
        await saveUser();
        await loadAllMoods(); // z. B. für die Mood-Badges
        await loadToday(); // heutiger Tag & Phase
        await loadMoodsOfMonth(currentYear, currentMonth + 1); // Stimmungskurve
        await loadStartOfPeriod(currentYear, currentMonth + 1); // Periode im Kalender
        await enrichUserWithCycleInfo(); // evtl. Sidebar

        const lazy =
          window.requestIdleCallback ||
          function (cb) {
            setTimeout(cb, 200); // Fallback für Browser ohne requestIdleCallback
          };

        lazy(() => {
          loadTipp(); // _Tipp des Tages   // kurz weg wegen chat guthaben.
           loadForumPosts();
  loadFriends();
        });
      }
    });
  });

  async function saveUser() {
    const token = get(jwt_token);
    try {
      await axios.post(api_root + "/api/user", null, {
        headers: { Authorization: `Bearer ${token}` },
      });
      console.log("User erfolgreich in MongoDB gespeichert.");
    } catch (e) {
      console.error("Fehler beim Speichern des Users:", e);
      showToast("Fehler beim Speichern des Users", "error");
    }
  }

  async function enrichUserWithCycleInfo() {
    const token = get(jwt_token);
    try {
      const res = await axios.get(api_root + "/api/profile/cycleinfo", {
        headers: { Authorization: `Bearer ${token}` },
      });

      const info = res.data;
      user.update((u) => ({
        ...u,
        cycleDay: info.cycleDay,
        cyclePhase: info.cyclePhase,
      }));
    } catch (e) {
      console.error("Fehler beim Laden der Zyklusinfo", e);
    }
  }

  //Login
  async function loginWithUsernameAndPassword(event) {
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

  async function loadStartOfPeriod(year, month) {
    try {
      const token = get(jwt_token);
      const response = await axios.get(
        api_root + `/api/cycle/cyclesOfMonth?year=${year}&month=${month}`,
        { headers: { Authorization: `Bearer ${token}` } },
      );
      const cycles = response.data;
      startOfPeriod = [];
      for (const cycle of cycles) {
        const startDate = new Date(cycle.startDate);
        if (
          startDate.getFullYear() === year &&
          startDate.getMonth() + 1 === month
        ) {
          startOfPeriod.push(startDate.getDate());
        }

        // alle perioden tage laden
        var logs = cycle.logs;
        for (const log of logs) {
          console.log("Log:", log.cyclePhase);
          if (log.cyclePhase === "MENSTRUATION") {
            const day = log.day;
            const logDate = new Date(cycle.startDate);

            // add days to startDate
            logDate.setDate(logDate.getDate() + day - 1);

            if (
              logDate.getFullYear() === year &&
              logDate.getMonth() + 1 === month
            ) {
              if (!startOfPeriod.includes(logDate.getDate())) {
                periodInCycle.push(logDate.getDate()); // nur die Tage die im Zyklus sind
              }
            }
          }
        }
      }
      console.log("Start of Period:", startOfPeriod);
      console.log("Period in Cycle:", periodInCycle);
    } catch (error) {
      console.error(error);
      startOfPeriod = [];
    }
  }

  //Loads

  async function loadTipp() {
    loading = true;
    try {
      const token = get(jwt_token);
      const response = await axios.get(api_root + "/api/cycle/tipp", {
        headers: { Authorization: `Bearer ${token}` },
      });
      tipps = response.data; // enthält genau 1 Tipp im Array
    } catch (error) {
      console.error("Fehler beim Laden des Tages-Tipps:", error);
      tipps = null;
    } finally {
      loading = false;
    }
  }

  async function loadToday() {
    try {
      const token = get(jwt_token);
      const response = await axios.get(api_root + "/api/cycle/today", {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data) {
        day = "" + response.data.day;
        console.log("Phase:", response.data);
        // Falls cyclePhase null oder leer, dann als "IDK" anzeigen
        cyclePhase = response.data.phase ? "" + response.data.phase : "IDK";

        await getCurrentCycleId();
      } else {
        day = "0";
        cyclePhase = "IDK";
      }
    } catch (error) {
      if (error.response?.status === 404) {
        day = "0";
        cyclePhase = "IDK";
        console.log("Noch kein Zyklus vorhanden – kein Problem.");
      } else {
        console.error(error);
        showToast("Fehler beim Laden des Tages", "error");
      }
    } finally {
      loadingDayInfo = 0;
    }
  }

  // holt alle möglichen moods
  async function loadAllMoods() {
    try {
      const token = get(jwt_token);
      const response = await axios.get(api_root + "/api/cycle/allMoods", {
        headers: { Authorization: `Bearer ${token}` },
      });
      moodCategoryData = response.data;
    } catch (error) {
      console.error(error);
      showToast("Fehler beim Laden der Moods", "error");
    }
  }

  // holt die geloggten moods des Monats
  async function loadMoodsOfMonth(year, month) {
    try {
      const token = get(jwt_token);
      const response = await axios.get(
        api_root + `/api/cycle/log/moods?year=${year}&month=${month}`,
        { headers: { Authorization: `Bearer ${token}` } },
      );
      moodData = response.data;
      console.log("Mood Data für Diagramm", response.data);

      await tick(); // 🔧 Wichtig! Canvas wartet auf DOM!
      drawMoodChart(); // Danach kann sicher gezeichnet werden
    } catch (error) {
      console.error(error);
    }
  }

  async function getCurrentCycleId() {
    try {
      const token = get(jwt_token);
      const response = await axios.get(api_root + "/api/cycle/currentId", {
        headers: { Authorization: `Bearer ${token}` },
      });
      cycleId = "" + response.data.cycleId;
    } catch (error) {
      console.error(error);
    }
  }

  function createNewCycle() {
    if (!selectedDateForNewCycle) {
      showToast("Kein Datum ausgewählt!", "warning");
      return;
    }
    // add one day to selectedDateForNewCycle
    startDate = selectedDateForNewCycle.toISOString().split("T")[0];
    let startDateObj = new Date(startDate);
    startDateObj.setDate(startDateObj.getDate() + 1);
    startDate = startDateObj.toISOString().split("T")[0];
    console.log("Startdatum für neuen Zyklus:", startDate);
    createCycle();

    selectedDateForNewCycle = null;
  }

  async function deleteCycleWithStartDate() {
    if (!selectedDate) {
      showToast("Bitte Startdatum wählen!", "warning");
      return;
    }
    // add one day to cycleDeleteDate
    let cycleDeleteDate = new Date(selectedDate);
    cycleDeleteDate.setDate(cycleDeleteDate.getDate() + 1);
    cycleDeleteDate = cycleDeleteDate.toISOString().split("T")[0];

    try {
      const token = get(jwt_token);
      await axios.post(
        api_root + "/api/cycle/delete",
        { cycleDeleteDate },
        {
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
        },
      );
      showToast("Zyklus gelöscht!", "success");
      loadToday();
      loadMoodsOfMonth(currentYear, currentMonth);
      showStartDateInput = false;
    } catch (error) {
      showToast(
        error.response?.status === 409
          ? "Zyklus existiert nicht!"
          : "Fehler beim Löschen",
        "error",
      );
    } finally {
      selectedDate = null;
    }
  }

  async function createCycle() {
    if (!startDate) {
      showToast("Bitte Startdatum wählen!", "warning");
      return;
    }
    // wenn startDate in der Zukunft ist, dann zeige Fehler
    const today = new Date();
    if (new Date(startDate) > today) {
      showToast("Startdatum in der Zukunft!", "warning");
      return;
    }

    let cycleLength = 0;

    // add one day to startDate
    let cycleStartDate = new Date(startDate);
    cycleStartDate = cycleStartDate.toISOString().split("T")[0];

    try {
      const token = get(jwt_token);
      await axios.post(
        api_root + "/api/cycle/create",
        { startDate: cycleStartDate, cycleLength },
        {
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
        },
      );
      showToast("Neuer Zyklus erstellt!", "success");
      await loadToday();
      await loadMoodsOfMonth(currentYear, currentMonth);
      await loadStartOfPeriod(currentYear, currentMonth + 1);
      await loadTipp();
      showStartDateInput = false;
    } catch (error) {
      showToast(
        error.response?.status === 409
          ? "Zyklus existiert schon!"
          : "Fehler beim Erstellen",
        "error",
      );
    }
  }

  async function updatePeriod(event) {
    const isChecked = event.target.checked;

    if (!selectedDate) {
      showToast("Kein Datum ausgewählt!", "warning");
      return;
    }

    try {
      // add one day to selectedDate
      let dateToUpdate = new Date(selectedDate);
      dateToUpdate.setDate(dateToUpdate.getDate() + 1);
      const formattedDate = dateToUpdate.toISOString().split("T")[0];

      const token = get(jwt_token);
      await axios.post(
        api_root + "/api/cycle/updatePeriod",
        {
          date: formattedDate,
          isPeriod: isChecked,
        },
        {
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
        },
      );

      showToast("Periodenstatus aktualisiert!", "success");
      loadMoodsOfMonth(currentYear, currentMonth + 1);
      loadStartOfPeriod(currentYear, currentMonth + 1);
    } catch (error) {
      console.error(error);
      showToast("Fehler beim Aktualisieren der Periode", "error");
    }
  }

  async function saveLog() {
    isSaving = true;
    if (!selectedDate) {
      showToast("Kein Datum ausgewählt!", "warning");
      return;
    }

    const cyclePhase = periodCheckbox ? "MENSTRUATION" : "IDK";
    console.log("cycledate:", formatDateLocal(selectedDate));

    try {
      const token = get(jwt_token);

      // Payload für das Log
      const logData = {
        date: formatDateLocal(selectedDate),
        moods: mood.map((m) => m.toUpperCase()),
        thoughts,
        wasActive,
        activity,
        cyclePhase,
        energyLevel,
      };

      await axios.post(api_root + "/api/cycle/saveLog", logData, {
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
      });

      // Periodentag ggf. lokal speichern
      const day = selectedDate.getDate();
      if (periodCheckbox) {
        if (!periodInCycle.includes(day)) {
          periodInCycle.push(day);
        }
      } else {
        periodInCycle = periodInCycle.filter((d) => d !== day);
      }

      // Zurücksetzen
      selectedDate = null;
      periodCheckbox = false;
      showToast("Log gespeichert!", "success");
      await loadMoodsOfMonth(currentYear, currentMonth + 1);
      await tick();
    } catch (error) {
      console.error(error);
      showToast("Fehler beim Speichern", "error");
    } finally {
      isSaving = false;
    }
  }

  function toggleMoodManual(moodOption) {
    if (mood.includes(moodOption)) {
      mood = mood.filter((m) => m !== moodOption);
    } else {
      mood = [...mood, moodOption];
    }
  }

  function previousMonth() {
    if (currentMonth === 0) {
      currentMonth = 11;
      currentYear--;
    } else {
      currentMonth--;
    }
    reloadMonthData();
  }

  function nextMonth() {
    if (currentMonth === 11) {
      currentMonth = 0;
      currentYear++;
    } else {
      currentMonth++;
    }
    reloadMonthData();
  }

  async function reloadMonthData() {
    // reset for new month
    startOfPeriod = [];
    periodInCycle = [];
    moodData = {};
    mood = [];

    animateCalendarChange();
    await Promise.all([
      loadMoodsOfMonth(currentYear, currentMonth + 1), // Achtung: Monats-Offset für die Moods API
      loadStartOfPeriod(currentYear, currentMonth + 1),
    ]);
  }

  function animateCalendarChange() {
    const calendar = document.querySelector(".calendar-grid");
    if (calendar) {
      calendar.classList.remove("fade-in");
      void calendar.offsetWidth; // Trick zum Neuladen der Animation
      calendar.classList.add("fade-in");
    }
  }
  function formatDateLocal(date) {
    const offsetDate = new Date(
      date.getTime() - date.getTimezoneOffset() * 60000,
    );
    return offsetDate.toISOString().split("T")[0];
  }
  function loadLogData(date) {
    // if date in future, return
    if (date > new Date()) {
      return;
    }
    const token = get(jwt_token);
    axios
      .get(api_root + `/api/cycle/getLogData?date=${formatDateLocal(date)}`, {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((response) => {
        const log = response.data;
        console.log("Log:", log);
        periodCheckbox = log.cyclePhase === "MENSTRUATION";
        mood = log.moods || [];
        thoughts = log.thoughts || "";
        wasActive = log.wasActive || false;
        activity = log.activity || "";
        energyLevel = log.energyLevel || "";
        selectedDate = date;
      })
      .catch((error) => {
        // wenn 404 dann kein log => Tag ist in keinem Zyklus => frage den User ob er einen neuen Zyklus starten will
        if (error.response && error.response.status === 404) {
          showToast("Kein Log für dieses Datum gefunden", "warning");
          selectedDateForNewCycle = date;
        } else {
          console.error("Fehler beim Laden der Log-Daten", error);
          showToast("Fehler beim Laden der Log-Daten", "error");
        }
      });
  }

  function openLogModal(date) {
    loadLogData(date);
  }

  function getDaysInMonth(year, month) {
    return new Date(year, month + 1, 0).getDate();
  }

  function getStartDay(year, month) {
    return new Date(year, month, 1).getDay();
  }

  function monthName(monthIndex) {
    return [
      "Januar",
      "Februar",
      "März",
      "April",
      "Mai",
      "Juni",
      "Juli",
      "August",
      "September",
      "Oktober",
      "November",
      "Dezember",
    ][monthIndex];
  }

  function phaseColor(phase) {
    switch (phase) {
      case "MENSTRUATION":
        return "#ff7da6";
      case "FOLLICULAR":
        return "#a0c4ff";
      case "OVULATION":
        return "#b5ead7";
      case "LUTEAL":
        return "#ffc6ff";
      default:
        return "#ffe8f0";
    }
  }

  function phaseDisplayName(phase) {
    switch (phase) {
      case "MENSTRUATION":
        return "Menstruation";
      case "FOLLICULAR":
        return "Follikelphase";
      case "OVULATION":
        return "Eisprung";
      case "LUTEAL":
        return "Lutealphase";
      case "IDK":
        return "Unbekannt"; // oder "Unbekannt", je nachdem
      default:
        return phase
          ? phase.charAt(0).toUpperCase() + phase.slice(1).toLowerCase()
          : "";
    }
  }

  const moodColors = {
    angry: "#FF6B6B",
    stressed: "#FF9B85",
    sad: "#A0C4FF",
    moody: "#D4A5A5",
    idk: "#D9D9D9",
    tired: "#B8B8B8",
    lazy: "#F4E1D2",
    relaxed: "#B7F0A7",
    happy: "#FFEB8A",
    excited: "#FFC3A0",
  };

  function moodValue(moodArray) {
    if (!moodArray || moodArray.length === 0) return null;

    let i = 0;

    // find mood value in moodCategoryData with same mood vlaue
    for (const mood of moodArray) {
      const moodObj = moodCategoryData.find((m) => m.mood === mood);
      if (moodObj) {
        i += moodObj.value;
      }
    }

    return i / moodArray.length;
  }

  function drawMoodChart() {
    console.log("🎯 drawMoodChart wurde aufgerufen");

    console.log("🧪 moodChartCanvas:", moodChartCanvas);

    if (!moodChartCanvas) {
      console.warn(
        "🚫 moodChartCanvas ist noch undefined – Chart wird nicht gezeichnet!",
      );
      return;
    }

    const ctx = moodChartCanvas.getContext("2d");
    if (moodChartCanvas._chart) {
      moodChartCanvas._chart.destroy();
    }

    const labels = [];
    const data = [];
    const pointColors = [];
    const daysInMonth = getDaysInMonth(currentYear, currentMonth);

    for (let day = 1; day <= daysInMonth; day++) {
      labels.push("" + day);
      const moods = moodData[day] || [];
      const avg = moodValue(moods);
      data.push(avg !== null ? avg : null);
      // Farbzuordnung:
      const mainMood = moods.length > 0 ? moods[0].toLowerCase() : "idk";
      pointColors.push(moodColors[mainMood] || "#D9D9D9");
    }

    moodChartCanvas._chart = new Chart(ctx, {
      type: "line",
      data: {
        labels,
        datasets: [
          {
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
            showLine: true,
            spanGaps: true,
          },
        ],
      },
      options: {
        responsive: true,
        plugins: {
          legend: {
            display: true,
            labels: {
              color: "#24292f",
              font: { size: 16, weight: "bold" },
              usePointStyle: true,
              padding: 24,
            },
          },
          tooltip: {
            backgroundColor: "#fff",
            titleColor: "#FF6B6B",
            bodyColor: "#222",
            borderColor: "#FF6B6B",
            borderWidth: 1,
            caretSize: 7,
            padding: 12,
            bodyFont: { weight: "normal", size: 15 },
            callbacks: {
              label: function (context) {
                const day = context.dataIndex + 1;
                const moods = moodData[day] || [];
                const readableMoods = moods.length
                  ? moods
                      .map(
                        (m) =>
                          m.charAt(0).toUpperCase() + m.slice(1).toLowerCase(),
                      )
                      .join(", ")
                  : "Keine Stimmung eingetragen";
                const value = context.parsed.y;
                // Emoji Punkt + Stimmungsfarben (optional, advanced)
                const moodLabels = moods.length
                  ? moods
                      .map((m) => {
                        let color = moodColors[m.toLowerCase()] || "#D9D9D9";
                        // Farbiges "●" als HTML (geht in Chart.js Tooltip ab v3 als plain Text NICHT, aber als Unicode Punkt schon)
                        return `● ${m.charAt(0).toUpperCase() + m.slice(1).toLowerCase()}`;
                      })
                      .join(", ")
                  : "Keine Stimmung eingetragen";
                return [` ${readableMoods}`];
              },
            },
          },
        },
        scales: {
          y: {
            beginAtZero: false,
            min: 1,
            max: 10,

            ticks: {
              stepSize: 1, // Immer genau 1 Schritt (1,2,3,...,10)
              autoSkip: false,
              color: "#888",
              callback: function (value) {
                return Number.isInteger(value) ? value : null; // Nur ganze Zahlen anzeigen
              },
            },
            grid: {
              color: "rgba(120,120,120,0.06)",
              borderDash: [2, 3],
              borderColor: "#f0f0f0",
            },
          },
          x: {
            title: {
              display: true,
              color: "#555",
            },
            ticks: {
              color: "#888",
              autoSkip: false, // WICHTIG: Keine Tage überspringen!
              maxRotation: 0, // Optional: Keine Rotation
              minRotation: 0, // Optional: Keine Rotation
              callback: function (value, index, values) {
                // Alle Tage anzeigen (1, 2, 3, ..., 31)
                return value;
              },
            },
            grid: {
              color: "rgba(120,120,120,0.06)",
              borderDash: [2, 3],
              borderColor: "#f0f0f0",
            },
          },
        },
      },
    });
  }
</script>

{#if $isAuthenticated}
  {#each $toasts as toast (toast.id)}
    <div class="alert alert-{toast.type} position-fixed top-0 end-0 m-3 shadow">
      {toast.message}
    </div>
  {/each}

  {#if loadingDayInfo}
    <div
      class="spinner-overlay d-flex justify-content-center align-items-center vh-100"
    >
      <div class="spinner-border-cylo" role="status" aria-label="Lade...">
        ✿
      </div>
    </div>
  {:else if Number(day) > 0}
    <div class="container">
      <div class="row g-6">
        <!-- SPALTE 1 -->
        <div class="col-lg-auto col-md-auto">
          <!-- Day/Phase Card -->
          <div class="card">
            <h1 class="h1 mb-2">Tag {day}</h1>
            <div class="h4 mb-3 text-muted">{phaseDisplayName(cyclePhase)}</div>
            {#if !showStartDateInput}
              <button
                class="btn btn-primary rounded-pill"
                on:click={() => (showStartDateInput = true)}
              >
                Neue Periode starten
              </button>
            {:else}
              <div class="d-flex gap-3 justify-content-center mt-3">
                <input
                  type="date"
                  class="form-control rounded-pill"
                  bind:value={startDate}
                />
                <button
                  class="btn btn-success rounded-pill"
                  on:click={createCycle}>Bestätigen</button
                >
              </div>
            {/if}
          </div>

          <!-- Kalender Card -->
          <div class="calendar-card">
            <div class="d-flex justify-content-between align-items-center mb-4">
              <button
                class="btn btn-light rounded-circle"
                on:click={previousMonth}>&larr;</button
              >
              <h3 class="h4 mb-0">{monthName(currentMonth)} {currentYear}</h3>
              <button class="btn btn-light rounded-circle" on:click={nextMonth}
                >&rarr;</button
              >
            </div>
            <div class="calendar-grid fade-in">
              {#each Array(getStartDay(currentYear, currentMonth)).fill(0) as _}
                <div class="calendar-day empty"></div>
              {/each}
              {#each Array(getDaysInMonth(currentYear, currentMonth)) as _, i}
                <div
                  class="calendar-day
                      {i + 1 === today.getDate() &&
                  currentMonth === today.getMonth()
                    ? 'calendar-day-current'
                    : ''}
                      {startOfPeriod.includes(i + 1)
                    ? 'calendar-day-period-start'
                    : ''}
                      {periodInCycle.includes(i + 1)
                    ? 'calendar-day-period-between'
                    : ''}"
                  on:click={() =>
                    openLogModal(new Date(currentYear, currentMonth, i + 1))}
                >
                  {i + 1}
                </div>
              {/each}
            </div>
          </div>
        </div>

        <!-- SPALTE 2 -->
        <div class="col-lg-auto col-md-auto">
          <!-- Tipp sdes Tages -->
          <div class="card">
            <h3 class="h4 mb-3">Tipp des Tages</h3>
            {#if loading}
              <p>Lade Tipp...</p>
            {:else if tipps?.tipps?.length > 0}
              <p>{tipps.tipps[0].description}</p>
            {:else}
              <p>Kein Tipp verfügbar.</p>
            {/if}
          </div>

          <!-- Monats-Stimmung Chart -->
          <div class="card">
            <h3 class="h4 mb-3">Monats-Stimmung</h3>
            <canvas bind:this={moodChartCanvas} height="280" width="400"
            ></canvas>
          </div>
        </div>

        <!-- SPALTE 3 -->
        <div class="col-lg-auto col-md-auto">
          <!-- Freunde Card -->
          <div class="card">
            <h3 class="h4 mb-3">Freunde</h3>
            <p>Freunde-Inhalte hier...</p>
          </div>

          <!-- Forum Card -->
          <div class="card">
            <h3 class="h4 mb-3">Forum</h3>
            <p>Forum-Inhalte hier...</p>
          </div>
        </div>
      </div>
    </div>
  {:else}
    <div
      class="container py-5 d-flex justify-content-center align-items-center"
    >
      <div class="card p-5 rounded-4 text-center" style="max-width: 480px">
        <h2 class="mb-3" style="color: #7c9c8d;">Willkommen bei Cylo</h2>
        <p class="text-muted mb-4">
          Es scheint, als hättest du noch keinen Zyklus angelegt. Um loszulegen,
          wähle bitte den ersten Tag deiner letzten Periode.
        </p>

        <input
          type="date"
          class="form-control rounded-pill mb-3"
          bind:value={startDate}
          style="background: #ffffff;"
        />

        <button
          class="btn btn-success w-100 rounded-pill mb-2"
          on:click={createCycle}
        >
          Zyklus anlegen
        </button>

        <small class="text-muted">
          Du kannst dieses Datum jederzeit anpassen.
        </small>
      </div>
    </div>
  {/if}
{:else}
  <div class="container py-5 d-flex justify-content-center">
    <div class="card shadow-sm p-4 rounded-4" style="max-width:400px;">
      <h2 class="h4 text-center mb-4">Login</h2>
      <form on:submit={loginWithUsernameAndPassword} bind:this={loginForm}>
        <input
          type="email"
          class="form-control rounded-pill mb-3"
          bind:value={username}
          placeholder="E-Mail"
          required
        />
        <input
          type="password"
          class="form-control rounded-pill mb-3"
          bind:value={password}
          placeholder="Passwort"
          required
        />
        <button class="btn btn-primary w-100 rounded-pill mb-2" type="submit"
          >Login</button
        >
        <div class="text-center">
          <a href="/signup" class="small">Neu registrieren</a>
        </div>
      </form>
    </div>
  </div>
{/if}

{#if selectedDate}
  <div class="modal-backdrop-blur">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content p-4 rounded-4">
        <h2 class="h4 mb-4 text-center">
          Log für {selectedDate.toLocaleDateString()}
        </h2>

        {#if startOfPeriod.includes(selectedDate.getDate())}
          <button
            class="btn btn-outline-secondary subtle-delete-btn w-100 rounded-pill mb-3"
            on:click={deleteCycleWithStartDate}
            style="font-size: 0.9rem; padding: 0.5rem 1rem;"
          >
            Diesen Zyklus entfernen
          </button>
        {/if}

        <div class="form-check mb-3">
          <input
            class="form-check-input"
            type="checkbox"
            id="periodCheckbox"
            bind:checked={periodCheckbox}
            on:change={updatePeriod}
          />
          <label class="form-check-label" for="periodCheckbox">
            Hatte Periode
          </label>
        </div>

        <div class="mb-3 text-start">
          <label for="energySlider" class="form-label">
            Energielevel: {energyLevel === "" ? "–" : energyLevel}
          </label>
          <input
            type="range"
            class="form-range"
            id="energySlider"
            min="0"
            max="10"
            step="1"
            bind:value={energyLevel}
          />
        </div>

        <div class="mood-selection">
          {#each moodCategoryData as moodOption}
            <div
              class="mood-badge {mood.includes(moodOption.mood.toUpperCase())
                ? 'selected'
                : ''}"
              on:click={() => toggleMoodManual(moodOption.mood.toUpperCase())}
            >
              {moodOption.mood}
            </div>
          {/each}
        </div>

        <div class="input-group-custom mb-3">
          <input
            type="text"
            class="form-control rounded-pill"
            placeholder="Sport oder Aktivität..."
            bind:value={activity}
          />
          <textarea
            class="form-control rounded-4 mt-2"
            rows="3"
            placeholder="Gedanken..."
            bind:value={thoughts}
          ></textarea>
        </div>

        <div class="form-check text-start mb-3">
          <input
            class="form-check-input"
            type="checkbox"
            bind:checked={wasActive}
            id="activeCheckbox"
          />
          <label class="form-check-label" for="activeCheckbox">
            Aktiv gewesen
          </label>
        </div>

        {#if !isSaving}
          <div class="d-flex gap-3 justify-content-between mt-3">
            <button
              class="btn btn-success w-50 rounded-pill"
              on:click={saveLog}
            >
              Speichern
            </button>
            <button
              class="btn btn-secondary w-50 rounded-pill"
              on:click={() => (selectedDate = null)}
            >
              Abbrechen
            </button>
          </div>
        {:else}
          <p class="text-center text-muted mt-3">
            Änderungen werden gespeichert...
          </p>
        {/if}
      </div>
    </div>
  </div>
{:else if selectedDateForNewCycle}
  <div class="modal-backdrop-blur">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content p-4 rounded-4">
        <h2 class="h4 mb-4 text-center">Neuen Zyklus starten</h2>
        <p>
          Ohhh... Es scheint, als wäre dieser Tag noch in keinem Zyklus
          festgehalten!
        </p>
        <p>
          Willst du am <b>{selectedDateForNewCycle.toLocaleDateString()}</b> einen
          neuen Zyklus starten?
        </p>
        <button
          class="btn btn-success w-100 rounded-pill mt-3"
          on:click={createNewCycle}
        >
          Neuen Zyklus starten
        </button>
        <button
          class="btn btn-secondary w-100 rounded-pill mt-2"
          on:click={() => (selectedDateForNewCycle = null)}
        >
          Abbrechen
        </button>
      </div>
    </div>
  </div>
{/if}

<!-- Verbesserte Struktur & Stylesss -->

<style>
  .modal-backdrop-blur {
    position: fixed;
    inset: 0;
    z-index: 1050;
    display: flex;
    align-items: center;
    justify-content: center;
    backdrop-filter: blur(10px);
    -webkit-backdrop-filter: blur(10px);
    background-color: rgba(255, 255, 255, 0.3);
  }

  :root {
    --primary-color: #9ead73;
    --accent-color: #f3d7d8;
    --highlight-color: #d3e2f1;
    --checkbox-color: #9ead73;
  }

  body {
    background-color: var(--background-color);
    color: var(--text-color);
  }

  .container {
    max-width: 1400px;
    margin: auto;
    padding: 0 1.5rem;
  }

  .dashboard-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(360px, 1fr));
    gap: 2rem;
    align-items: start;
    margin-top: 2rem;
  }

  .card,
  .calendar-card {
    background: #ffffff;
    border-radius: 1.5rem;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
    padding: 1.8rem;
    min-height: 280px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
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
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 500;
    font-size: 1rem;
    background: #f6f3f0;
    border-radius: 50%;
    width: 44px;
    height: 44px;
    transition: 0.2s ease;
    color: var(--text-color);
  }

  .calendar-day:hover {
    background: #ece7e3;
    cursor: pointer;
  }

  .calendar-day-current {
    background: var(--primary-color);
    color: white;
  }

  .calendar-day-period-start,
  .calendar-day-period-between {
    background: var(--secondary-color);
    color: #333;
  }

  .modal-content {
    background: var(--background-color);
    padding: 2rem;
    border-radius: 1.5rem;
    box-shadow: 0 4px 24px rgba(0, 0, 0, 0.05);
    color: var(--text-color);
  }
  .modal-dialog {
    max-width: 420px;
    width: 90%;
    margin: auto;
  }

  .modal-content {
    background: var(--background-color, #fff);
    padding: 1.5rem;
    border-radius: 1rem;
    box-shadow: 0 4px 24px rgba(0, 0, 0, 0.05);
    color: var(--text-color, #222);
  }
  .mood-selection {
    display: flex;
    flex-wrap: wrap;
    gap: 0.7rem;
    justify-content: center;
    margin-bottom: 1.2rem;
  }

  .mood-badge {
    background: var(--highlight-color);
    padding: 0.5rem 1rem;
    border-radius: 2rem;
    font-weight: 500;
    font-size: 0.95rem;
    color: var(--text-color);
    border: 1px solid transparent;
    transition: 0.2s ease-in-out;
    user-select: none;
    cursor: pointer;
  }

  .mood-badge:hover {
    background-color: var(--accent-color);
  }

  .mood-badge.selected {
    background: var(--primary-color);
    color: white;
    font-weight: 600;
  }

  .input-group-custom {
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }

  .form-check {
    display: flex;
    align-items: center;
    gap: 0.6rem;
  }

.form-range {
  -webkit-appearance: none;
  appearance: none;
  width: 100%;
  height: 3px; /* leicht höher, damit Thumb mittig sitzt */
  background: #e6e8eb;
  border-radius: 2px;
  position: relative;
  margin-top: 0.4rem;
}

.form-range::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  height: 20px;
  width: 20px;
  background: var(--primary-color); /* z. B. Salbeigrün */
  border: 2px solid white;
  border-radius: 50%;
  position: relative;
  top: 50%;
  transform: translateY(-30%);
  cursor: pointer;
}

.form-range::-moz-range-thumb {
  height: 14px;
  width: 14px;
  background: var(--primary-color);
  border: 2px solid white;
  border-radius: 50%;
  position: relative;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
}

  .form-check-input:checked {
    background-color: var(--checkbox-color);
    border-color: var(--checkbox-color);
  }

  .btn-success {
    background-color: var(--primary-color);
    color: white;
    border: none;
  }

  .btn-success:hover {
    background-color: #819d5a;
  }

  .btn-secondary {
    background-color: var(--accent-color);
    color: var(--text-color);
    border: none;
  }

  .btn-secondary:hover {
    background-color: #eacbcc;
  }

  .btn-primary {
    background-color: var(--primary-color);
    color: white;
    border: none;
  }

  .btn-primary:hover {
    background-color: #819d5a;
  }

  .spinner-border-cylo {
    font-size: 3.5rem;
    color: var(--primary-color);
    animation: spin 2s linear infinite;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  @keyframes spin {
    to {
      transform: rotate(360deg);
    }
  }

  @media (max-width: 768px) {
    .dashboard-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
