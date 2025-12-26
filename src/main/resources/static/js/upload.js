document.getElementById("uploadForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const file = document.getElementById("pdfFile").files[0];
    const title = document.getElementById("testTitle").value;

    if (!file) {
        alert("PDF seçilməyib!");
        return;
    }

    let formData = new FormData();
    formData.append("file", file);
    formData.append("title", title);

    const res = await fetch("/api/tests/upload", {
        method: "POST",
        body: formData
    });

    const text = await res.text();
    document.getElementById("uploadStatus").textContent = text;

    if (res.ok) {
        alert("PDF uğurla yükləndi");
    } else {
        alert("Yükləmə zamanı xəta baş verdi");
    }

    // istəsən birbaşa index.html-ə qaytaraq
    window.location.href = "index.html";
});
