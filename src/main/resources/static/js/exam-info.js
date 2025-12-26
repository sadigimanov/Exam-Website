window.onload = async () => {
    const testId = new URLSearchParams(window.location.search).get("testId");

    if (!testId) {
        console.error("testId tapılmadı!");
        return;
    }

    // input-a yazırıq
    document.getElementById("testIdHidden").value = testId;

    // BACKEND-dən test məlumatı alırıq
    const res = await fetch(`/api/tests/${testId}`);
    const test = await res.json();

    // İmtahan adını doldururuq
    document.getElementById("examTitle").textContent = test.title;

    // Sual sayını doldururuq
    document.getElementById("questionCount").textContent = test.questions.length;
};

// ============= İmtahana başlama düyməsi =============
document.getElementById("startExamBtn").onclick = () => {
    const start = Number(document.getElementById("startRange").value);
    const end = Number(document.getElementById("endRange").value);
    const testId = document.getElementById("testIdHidden").value;

    const showCorrect = document.getElementById("showCorrectToggle").checked;

    // interval + showCorrect yadda saxlanır
    localStorage.setItem("questionRange", JSON.stringify({
        start,
        end,
        showCorrect
    }));

    // keçid
    window.location.href = `exam.html?testId=${testId}`;
};
