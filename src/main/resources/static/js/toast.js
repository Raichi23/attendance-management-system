window.addEventListener("DOMContentLoaded", () => {
  const toasts = document.querySelectorAll(".js-toast");

  toasts.forEach((toast) => {
    setTimeout(() => {
      toast.classList.add("app-toast-hide");
    }, 2500);

    setTimeout(() => {
      toast.remove();
    }, 3000);
  });
});