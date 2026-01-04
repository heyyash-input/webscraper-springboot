function scrape() {
    let url = document.getElementById("urlInput").value;

    fetch(`/api/scrape?url=${encodeURIComponent(url)}`)
        .then(res => res.json())
        .then(data => {

            document.getElementById("images").innerHTML =
                data.images.map(img =>
                    `<img src="${img}" width="120" class="m-2">`
                ).join("");

            document.getElementById("links").innerHTML =
                data.links.map(link =>
                    `<p><a href="${link}" target="_blank">${link}</a></p>`
                ).join("");

            document.getElementById("videos").innerHTML =
                data.videos.map(v =>
                    `<video src="${v}" width="250" controls class="m-2"></video>`
                ).join("");
        });
}

// Confetti on page load
window.addEventListener("load", () => {
    const colors = ["#ffffff", "#ffd166", "#06d6a0", "#ef476f", "#118ab2"];
    for (let i = 0; i < 80; i++) {
        const c = document.createElement("div");
        c.className = "confetti";
        c.style.left = Math.random() * 100 + "vw";
        c.style.backgroundColor =
            colors[Math.floor(Math.random() * colors.length)];
        c.style.animationDelay = Math.random() * 1.5 + "s";
        document.body.appendChild(c);
        setTimeout(() => c.remove(), 4000);
    }
});
