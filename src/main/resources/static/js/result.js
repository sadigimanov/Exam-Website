window.onload = () => {
    const data = JSON.parse(localStorage.getItem("examResult"));

    if (!data) {
        document.querySelector(".content").innerHTML =
            "<h2>Nəticə tapılmadı!</h2>";
        return;
    }

    // Bal = doğru cavab × 2
    const score = data.correct * 2;

    // Ümumi məlumatları yazırıq
    document.getElementById("subject").textContent = data.subject ?? "-";
    document.getElementById("start").textContent = data.startTime ?? "-";
    document.getElementById("end").textContent = data.endTime ?? "-";
    document.getElementById("duration").textContent = data.duration ?? "-";
    document.getElementById("totalQuestions").textContent = data.totalQuestions;
    document.getElementById("status").textContent = "Tamamlandı";
    document.getElementById("score").textContent = score;

    // Səhv cavablar
    const wrongDiv = document.getElementById("wrongAnswersList");

    if (!data.wrongAnswers || data.wrongAnswers.length === 0) {
        wrongDiv.innerHTML = "<p>Bütün cavablar düzgündür.</p>";
        return;
    }

    wrongDiv.innerHTML = ""; // təmizləyək

    data.wrongAnswers.forEach((item, index) => {

        wrongDiv.innerHTML += `
            <div class="wrong-box">
                <p><strong>Sual ${index + 1}:</strong> ${item.questionText}</p>

                <table class="wrong-table">
                    <tr>
                        <td><strong>Düzgün cavab:</strong></td>
                        <td style="color: green">${item.correctAnswer}</td>
                    </tr>
                    <tr>
                        <td><strong>Sizin cavabınız:</strong></td>
                        <td style="color: red">${item.userAnswer}</td>
                    </tr>
                </table>

                <hr>
            </div>
        `;
    });
};
