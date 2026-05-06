document.querySelectorAll("[data-product-id]").forEach((button) => {
  button.addEventListener("click", () => {
    const select = document.querySelector("select[name='productId']");
    if (select) {
      select.value = button.dataset.productId;
      select.focus();
    }
  });
});
