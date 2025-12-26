document.addEventListener("DOMContentLoaded", () => {

    // "İmtahan ver" düymələri
    // document.querySelectorAll(".btn-take-exam").forEach(btn => {
    //     btn.addEventListener("click", () => {
    //         const id = btn.dataset.testId;
    //         window.location.href = `exam-info.html?testId=${id}`;
    //     });
    // });

    // "Sil" düymələri
    document.querySelectorAll(".btn-delete").forEach(btn => {
        btn.addEventListener("click", async () => {
            const id = btn.dataset.testId;

            if(!confirm("Bu imtahanı silməyə əminsiniz?")) return;

            try {
                const res = await fetch(`/api/tests/${id}`, {
                    method: "DELETE"
                });

                if(res.ok){
                    alert("Silindi");
                    location.reload();
                } else {
                    alert("Silmək mümkün olmadı");
                }

            } catch (err){
                console.error(err);
                alert("Server xətası");
            }
        });
    });

});

/** upload hissesi */

async function loadTests() {
    const res = await fetch("/api/tests");
    const tests = await res.json();

    const body = document.getElementById("testsTable");
    body.innerHTML = "";

    tests.forEach(test => {
        body.innerHTML += `
            <tr>
                <td>${test.title}</td>
                <td>0.00 AZN</td>
                <td>
                    <button class="btn-blue" onclick="startExam(${test.id})">İmtahan ver</button>
                    <button class="btn-red" onclick="deleteTest(${test.id})">Sil</button>
                </td>
            </tr>
        `;
    });
}

function startExam(id) {
    window.location.href = "exam-info.html?testId=" + id;
}

function deleteTest(id) {
    fetch("/api/test/delete/" + id, { method: "DELETE" })
        .then(r => r.text())
        .then(msg => {
            alert(msg);
            loadTests();
        });
}

window.onload = loadTests;