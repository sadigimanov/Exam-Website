// INDEX.HTML – İmtahan ver butonları
document.querySelectorAll("[data-test-id]").forEach(btn => {
    btn.addEventListener("click", () => {
        const testId = btn.getAttribute("data-test-id");
        window.location.href = `exam-info.html?testId=${testId}`;
    });
});


// EXAM-INFO.HTML – İmtahana başla
const startBtn = document.getElementById("startExamBtn");

if (startBtn) {
    startBtn.addEventListener("click", () => {
        const params = new URLSearchParams(window.location.search);
        const testId = params.get("testId");

        if (!testId) {
            alert("Test ID tapılmadı!");
            return;
        }

        window.location.href = `exam.html?testId=${testId}`;
    });
}
