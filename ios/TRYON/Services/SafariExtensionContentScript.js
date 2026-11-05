// alltryon Lens - Content Script for Safari Web Extension
// Detects and captures garment imagery from supported e-commerce websites (Zara, Trendyol, ASOS)

(function() {
    function injectTryOnPill() {
        if (document.getElementById("alltryon-lens-pill")) return;

        const pill = document.createElement("div");
        pill.id = "alltryon-lens-pill";
        pill.innerHTML = `
            <div style="
                position: fixed;
                bottom: 24px;
                right: 24px;
                z-index: 999999;
                background: #171B1A;
                color: #FFFFFF;
                border: 1.5px solid #D7F17A;
                border-radius: 999px;
                padding: 10px 18px;
                box-shadow: 0 8px 30px rgba(0,0,0,0.35);
                font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                font-size: 13px;
                font-weight: 600;
                cursor: pointer;
                display: flex;
                align-items: center;
                gap: 8px;
            ">
                <span style="color: #D7F17A; font-size: 16px;">✦</span>
                <span>alltryon Lens • Geyimi Sına</span>
            </div>
        `;

        pill.addEventListener("click", () => {
            // Find main product image on page
            let candidateImg = document.querySelector("meta[property='og:image']")?.content ||
                               document.querySelector(".product-detail-image img, .carousel-item img, img[data-test='product-image']")?.src;

            if (!candidateImg) {
                const largestImg = Array.from(document.querySelectorAll("img"))
                    .filter(img => img.width > 200 && img.height > 200)
                    .sort((a, b) => (b.width * b.height) - (a.width * a.height))[0];
                candidateImg = largestImg?.src;
            }

            if (candidateImg) {
                browser.runtime.sendMessage({
                    action: "captureGarment",
                    imageURL: candidateImg,
                    pageURL: window.location.href,
                    title: document.title
                });
                alert("alltryon Lens: Geyim tətbiqə göndərildi!");
            } else {
                alert("alltryon Lens: Geyim şəkli aşkarlanmadı.");
            }
        });

        document.body.appendChild(pill);
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", injectTryOnPill);
    } else {
        injectTryOnPill();
    }
})();
