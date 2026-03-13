window.addEventListener("DOMContentLoaded", () => {
  const toast = document.getElementById("toast");

  if (!toast) return;

  // フェードアウト
  setTimeout(() => {
    toast.classList.add("fade-out");
  }, 3000);

  // 削除
  setTimeout(() => {
    toast.remove();
  }, 3500);
});

// 時計更新処理
function updateClock() {
    const now = new Date();

    const hours = now.getHours();
    const minutes = now.getMinutes();
    const seconds = now.getSeconds();

    // デジタル表示
    const digital = 
        String(hours).padStart(2, '0') + ":" +
        String(minutes).padStart(2, '0') + ":" +
        String(seconds).padStart(2, '0');

    document.getElementById("digitalClock").textContent = digital;
}

// 1秒ごと更新
setInterval(updateClock, 1000);
updateClock();