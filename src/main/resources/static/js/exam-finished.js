// exam-finished.js

window.onload = () => {
    const data = JSON.parse(localStorage.getItem("examResult"));

    if (!data) {
        document.querySelector(".exam-finished-box").innerHTML =
            "<h2>Nəticə tapılmadı!</h2>";
        return;
    }

    const score =(data.correct)*2;

    document.getElementById("score").textContent = score;
    document.getElementById("correct").textContent = data.correct;
    document.getElementById("wrong").textContent = data.wrong;
    document.getElementById("total").textContent = data.totalQuestions;
};
