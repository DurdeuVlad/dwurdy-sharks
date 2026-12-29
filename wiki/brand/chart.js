// Filters the size chart on "All 32 to scale".
(() => {
  const form = document.querySelector("[data-sieve]");
  if (!form) return;
  const all = [...document.querySelectorAll(".lineup [data-is]")];
  const out = form.querySelector("output");
  const run = () => {
    const want = [...form.querySelectorAll(":checked")].map(i => i.value).filter(Boolean);
    let n = 0;
    for (const a of all) {
      const is = a.dataset.is.split(" ");
      a.hidden = !want.every(w => is.includes(w));
      if (!a.hidden) n++;
    }
    out.textContent = !want.length ? "" : n ? `${n} of ${all.length}` : "None here. Choose other water.";
  };
  form.addEventListener("change", run);
  form.addEventListener("submit", e => e.preventDefault());
  run();
})();
