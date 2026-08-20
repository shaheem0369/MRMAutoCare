document.addEventListener("DOMContentLoaded", () => {
    const sidebar = document.querySelector(".sidebar");
    const overlay = document.querySelector(".sidebar-overlay");
    const toggle = document.querySelector("[data-sidebar-toggle]");
    const closeSidebar = () => { sidebar?.classList.remove("open"); overlay?.classList.remove("open"); };
    toggle?.addEventListener("click", () => { sidebar?.classList.toggle("open"); overlay?.classList.toggle("open"); });
    overlay?.addEventListener("click", closeSidebar);
    document.querySelectorAll(".nav-link").forEach(link => link.addEventListener("click", closeSidebar));

    document.querySelectorAll("form[data-confirm]").forEach(form => {
        form.addEventListener("submit", event => {
            if (!window.confirm(form.dataset.confirm || "Are you sure?")) event.preventDefault();
        });
    });
    document.querySelectorAll("[data-alert-close]").forEach(button => button.addEventListener("click", () => button.closest(".alert")?.remove()));
    document.querySelectorAll("[data-print]").forEach(button => button.addEventListener("click", () => window.print()));

    document.querySelectorAll("[data-toggle-password]").forEach(button => {
        button.addEventListener("click", () => {
            const input = button.parentElement?.querySelector("input");
            if (!input) return;
            const showing = input.type === "text";
            input.type = showing ? "password" : "text";
            button.textContent = showing ? "Show" : "Hide";
            button.setAttribute("aria-label", showing ? "Show password" : "Hide password");
        });
    });

    const jobCardForm = document.querySelector("[data-job-card-form]");
    if (jobCardForm) {
        const rows = jobCardForm.querySelector("[data-parts-rows]");
        const rowTemplate = jobCardForm.querySelector("[data-part-row-template]");
        const totalOutput = jobCardForm.querySelector("[data-parts-total]");
        const emptyState = jobCardForm.querySelector("[data-parts-empty]");
        let nextPartIndex = rows?.querySelectorAll("[data-part-row]").length || 0;
        const money = new Intl.NumberFormat("en-LK", { style: "currency", currency: "LKR", minimumFractionDigits: 2 });

        const refreshPartsTotal = () => {
            let total = 0;
            rows?.querySelectorAll("[data-part-row]").forEach(row => {
                const select = row.querySelector("[data-part-select]");
                const quantityInput = row.querySelector("[data-part-quantity]");
                const option = select?.selectedOptions?.[0];
                const price = Number(option?.dataset.price || 0);
                const stock = Number(option?.dataset.stock || 0);
                const quantity = Math.max(0, Number(quantityInput?.value || 0));
                if (quantityInput) {
                    if (select?.value && stock >= 0) quantityInput.max = String(stock);
                    else quantityInput.removeAttribute("max");
                }
                const lineTotal = price * quantity;
                total += lineTotal;
                const priceOutput = row.querySelector("[data-part-price]");
                const lineOutput = row.querySelector("[data-part-line-total]");
                if (priceOutput) priceOutput.textContent = money.format(price);
                if (lineOutput) lineOutput.textContent = money.format(lineTotal);
            });
            if (totalOutput) totalOutput.textContent = money.format(total);
            emptyState?.classList.toggle("is-hidden", Boolean(rows?.querySelector("[data-part-row]")));
        };

        const bindPartRow = row => {
            row.querySelector("[data-part-select]")?.addEventListener("change", refreshPartsTotal);
            row.querySelector("[data-part-quantity]")?.addEventListener("input", refreshPartsTotal);
            row.querySelector("[data-remove-part]")?.addEventListener("click", () => {
                row.remove();
                refreshPartsTotal();
            });
        };

        rows?.querySelectorAll("[data-part-row]").forEach(bindPartRow);
        jobCardForm.querySelector("[data-add-part]")?.addEventListener("click", () => {
            if (!rows || !rowTemplate) return;
            const wrapper = document.createElement("div");
            wrapper.innerHTML = rowTemplate.innerHTML.replaceAll("__INDEX__", String(nextPartIndex++));
            const row = wrapper.firstElementChild;
            if (!row) return;
            rows.insertBefore(row, emptyState || null);
            bindPartRow(row);
            refreshPartsTotal();
            row.querySelector("select")?.focus();
        });
        refreshPartsTotal();
    }

});
