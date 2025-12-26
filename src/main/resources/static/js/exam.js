// =============================
// exam.js — CLEAN WORKING VERSION
// =============================


// Global dəyişənlər
let testId = null;
let testData = null;

let currentIndex = 0;
let userAnswers = {};


// =============================
// PAGE LOAD
// =============================
window.onload = async function () {

    testId = getTestIdFromUrl();

    if (!testId) {
        alert("Test ID tapılmadı!");
        return;
    }

    // SHOW CORRECT BUTTON CHECK
    const range = JSON.parse(localStorage.getItem("questionRange"));

    if (range && range.showCorrect) {
        const btn = document.getElementById("showCorrectBtn");
        if (btn) btn.style.display = "inline-block";
    }


    // LOAD TEST
    await loadTestData(testId);

    // RENDER FIRST QUESTION
    renderQuestion(currentIndex);

    // START TIMER (120 dəqiqə)
    startTimer(120 * 60);

    console.log("EXAM STARTED – testId:", testId);
};


// =============================
// URL-dən testId götürmək
// =============================
function getTestIdFromUrl() {
    const params = new URLSearchParams(window.location.search);
    return params.get("testId");
}


// =============================
// Backend-dən test-i götürmək
// =============================
async function loadTestData(id) {
    const response = await fetch(`/api/tests/${id}`);
    testData = await response.json();
    console.log("LOADED TEST:", testData);
    console.log("QUESTIONS:", testData.questions);
}



// =============================
// Sualları ekrana yazdırmaq
// =============================
function renderQuestion(index) {

    const q = testData.questions[index];

    document.getElementById("questionText").innerHTML =
        `<strong>Sual ${index + 1}.</strong> ${q.text}`;

    const optionsDiv = document.getElementById("optionsContainer");
    optionsDiv.innerHTML = "";

    q.options.forEach(opt => {
        const checked = userAnswers[q.id] === opt.id ? "checked" : "";

        optionsDiv.innerHTML += `
            <label>
                <input type="radio" name="question" value="${opt.id}" ${checked}>
                ${opt.text}
            </label>
        `;
    });

    document.getElementById("prevBtn").disabled = index === 0;
    document.getElementById("nextBtn").disabled = index === testData.questions.length - 1;
}



// =============================
// Cavab yadda saxlamaq
// =============================
function saveAnswer() {
    const q = testData.questions[currentIndex];
    const selected = document.querySelector("input[name='question']:checked");

    if (selected) {
        userAnswers[q.id] = parseInt(selected.value);
    }
}



// =============================
// NEXT QUESTION
// =============================
document.getElementById("nextBtn").onclick = () => {
    saveAnswer();
    if (currentIndex < testData.questions.length - 1) {
        currentIndex++;
        renderQuestion(currentIndex);
    }
};



// =============================
// PREVIOUS QUESTION
// =============================
document.getElementById("prevBtn").onclick = () => {
    saveAnswer();
    if (currentIndex > 0) {
        currentIndex--;
        renderQuestion(currentIndex);
    }
};



// =============================
// İmtahanı bitir
// =============================
document.getElementById("finishExamBtn").onclick = async () => {

    if (!confirm("Bitirmək istədiyinizə əminsiniz?")) return;

    console.log("FINISH CLICKED");

    saveAnswer();

    const answersArray = Object.keys(userAnswers).map(qId => ({
        questionId: Number(qId),
        optionId: userAnswers[qId]
    }));

    try {
        const res = await fetch(`/api/tests/${testId}/submit`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ answers: answersArray })
        });

        const data = await res.json();

        localStorage.setItem("examResult", JSON.stringify(data));
        window.location.href = "exam-finished.html";
    }
    catch (err) {
        console.error("ERROR:", err);
        alert("Server xətası");
    }
};



// =============================
// TIMER
// =============================
let timerInterval;

function startTimer(seconds) {
    const timerLabel = document.querySelector(".exam-timer");

    timerInterval = setInterval(() => {
        const min = Math.floor(seconds / 60);
        const sec = seconds % 60;

        timerLabel.textContent = `(${min} dəqiqə ${sec} saniyə)`;

        if (seconds <= 0) {
            clearInterval(timerInterval);
            document.getElementById("finishExamBtn").click();
        }

        seconds--;
    }, 1000);
}



// =============================
// DOĞRU CAVABI GÖSTƏR BUTONU
// =============================
document.getElementById("showCorrectBtn").onclick = () => {

    const q = testData.questions[currentIndex];
    const correctOption = q.options.find(o => o.correct);

    if (!correctOption) {
        alert("Doğru cavab tapılmadı.");
        return;
    }

    document.querySelectorAll("input[name='question']").forEach(i => {
        if (parseInt(i.value) === correctOption.id) {
            i.parentElement.style.background = "#d4f8cf";
        } else {
            i.parentElement.style.background = "transparent";
        }
    });
};
