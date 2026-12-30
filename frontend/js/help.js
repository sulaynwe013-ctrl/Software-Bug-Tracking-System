
// ========================================
// HELP & SUPPORT PAGE
// ========================================

document.addEventListener("DOMContentLoaded", () => {

    // ------------------------------------
    // 1. FAQ DATA
    // ------------------------------------

    const faqData = [

        // PROJECTS
        {
            category: "Projects",
            question: "How do I create a new project?",
            answer: "Go to the Projects page and click the New Project button. Enter the project name, project key, and description. Then click Create Project to create your project."
        },
        {
            category: "Projects",
            question: "What are Active and Completed projects?",
            answer: "Active projects are projects that are still being worked on. Completed projects are projects whose work has been finished."
        },
        {
            category: "Projects",
            question: "How do I add members to a project?",
            answer: "Open your project and go to the Members section. A Project Manager can search for users by username or email, select a project role, and add them to the project."
        },
        {
            category: "Projects",
            question: "Who can manage project members?",
            answer: "Only the Project Manager can add members, remove members, or change their project roles. Developers and QA Testers cannot manage project membership."
        },

        // BUGS
        {
            category: "Bugs",
            question: "How do I report a new bug?",
            answer: "Open the Bugs page or select a project and use the option to create a new bug. Enter the bug title and description, select the priority and severity, and submit the bug."
        },
        {
            category: "Bugs",
            question: "What are the available bug statuses?",
            answer: "BugTrack uses four statuses: OPEN, IN_PROGRESS, RESOLVED, and CLOSED. These statuses represent the progress of a reported bug."
        },
        {
            category: "Bugs",
            question: "What is the difference between Priority and Severity?",
            answer: "Priority indicates how urgently a bug should be fixed. Severity describes how seriously the bug affects the software."
        },
        {
            category: "Bugs",
            question: "How can I assign a bug to a developer?",
            answer: "Open the relevant bug and use the assignee option to select an eligible project developer. Only members with the appropriate project role can be assigned."
        },
        {
            category: "Bugs",
            question: "Can I update a bug status?",
            answer: "Yes. A Project Manager or the developer assigned to the bug can update its status according to the project's bug workflow."
        },
        {
            category: "Bugs",
            question: "Can I add comments to a bug?",
            answer: "Yes. Open the bug details page to view the comments section and add a comment. You can also manage your own comments according to the available options."
        },

        // MEMBERS
        {
            category: "Members",
            question: "What does Your Coworkers & Collaborators mean?",
            answer: "This section displays enabled users who have collaborated with you in at least one project. A collaborator is counted once even if you have worked together on multiple projects."
        },
        {
            category: "Members",
            question: "Can I search for users who are not my collaborators?",
            answer: "Yes. Use the Members page search box to find enabled BugTrack users by username or email. Search results are separate from your collaborator list."
        },
        {
            category: "Members",
            question: "How can I view another user's profile?",
            answer: "Go to the Members page, find the user you want to view, and click View Profile. The profile page displays the available profile information, skills, and project contributions."
        },

        // ACCOUNT
        {
            category: "Account",
            question: "How do I update my profile information?",
            answer: "Open your Profile page to manage the profile information and features currently supported by your account."
        },
        {
            category: "Account",
            question: "Can I change my username or email address?",
            answer: "Username and email editing are not currently available in the application. These features may be added in a future update."
        },
        {
            category: "Account",
            question: "How do I change the application theme?",
            answer: "Use the theme toggle button in the top navigation bar to switch between Light Mode and Dark Mode. Your selected theme is managed by the existing application theme system."
        },
        {
            category: "Account",
            question: "How can I get help if I encounter a problem?",
            answer: "Check the FAQ and User Guide sections first. Contact support when support contact information becomes available."
        }

    ];


    // ------------------------------------
    // 2. DOM ELEMENTS
    // ------------------------------------

    const helpSearch = document.getElementById("helpSearch");
    const clearHelpSearch = document.getElementById("clearHelpSearch");

    const faqAccordion = document.getElementById("faqAccordion");
    const faqEmptyState = document.getElementById("faqEmptyState");

    const faqResultCount = document.getElementById("faqResultCount");
    const activeCategoryLabel = document.getElementById("activeCategoryLabel");

    const categoryCards = document.querySelectorAll(".help-category-card");

    const resetHelpFilter = document.getElementById("resetHelpFilter");
    const clearHelpFilters = document.getElementById("clearHelpFilters");

    let selectedCategory = "ALL";


    // ------------------------------------
    // 3. HELPER FUNCTION
    // ------------------------------------

    function escapeHTML(value) {
        return String(value).replace(/[&<>"']/g, character => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[character]);
    }


    // ------------------------------------
    // 4. RENDER FAQ
    // ------------------------------------

    function renderFAQs() {

        const keyword = helpSearch.value.trim().toLowerCase();

        const filteredFAQs = faqData.filter(faq => {

            const matchesCategory =
                selectedCategory === "ALL" ||
                faq.category === selectedCategory;

            const searchableText = (
                faq.question + " " + faq.answer + " " + faq.category
            ).toLowerCase();

            const matchesSearch =
                keyword === "" || searchableText.includes(keyword);

            return matchesCategory && matchesSearch;

        });


        faqAccordion.innerHTML = "";

        faqResultCount.textContent =
            `Showing ${filteredFAQs.length} of ${faqData.length} questions`;

        activeCategoryLabel.textContent =
            selectedCategory === "ALL"
                ? "All Categories"
                : selectedCategory;


        if (filteredFAQs.length === 0) {

            faqEmptyState.classList.remove("d-none");
            faqAccordion.classList.add("d-none");

            return;

        }

        faqEmptyState.classList.add("d-none");
        faqAccordion.classList.remove("d-none");


        filteredFAQs.forEach((faq, index) => {

            const questionId = `faqQuestion${index}`;
            const answerId = `faqAnswer${index}`;

            const faqItem = document.createElement("div");

            faqItem.className = "accordion-item";

            faqItem.innerHTML = `
                <h2 class="accordion-header" id="${questionId}">

                    <button
                        class="accordion-button collapsed"
                        type="button"
                        data-bs-toggle="collapse"
                        data-bs-target="#${answerId}"
                        aria-expanded="false"
                        aria-controls="${answerId}">

                        ${escapeHTML(faq.question)}

                    </button>

                </h2>

                <div
                    id="${answerId}"
                    class="accordion-collapse collapse"
                    aria-labelledby="${questionId}"
                    data-bs-parent="#faqAccordion">

                    <div class="accordion-body">

                        <span class="help-faq-category">
                            ${escapeHTML(faq.category)}
                        </span>

                        <p class="mb-0">
                            ${escapeHTML(faq.answer)}
                        </p>

                    </div>

                </div>
            `;

            faqAccordion.appendChild(faqItem);

        });

    }


    // ------------------------------------
    // 5. SEARCH FAQ
    // ------------------------------------

    helpSearch.addEventListener("input", () => {

        clearHelpSearch.classList.toggle(
            "visible",
            helpSearch.value.length > 0
        );

        renderFAQs();

    });


    clearHelpSearch.addEventListener("click", () => {

        helpSearch.value = "";

        clearHelpSearch.classList.remove("visible");

        renderFAQs();

        helpSearch.focus();

    });


    // ------------------------------------
    // 6. CATEGORY FILTER
    // ------------------------------------

    categoryCards.forEach(card => {

        card.addEventListener("click", () => {

            selectedCategory = card.dataset.category;

            categoryCards.forEach(item => {
                item.classList.toggle("active", item === card);
            });

            renderFAQs();

            document.getElementById("faqSection").scrollIntoView({
                behavior: "smooth",
                block: "start"
            });

        });

    });


    // ------------------------------------
    // 7. RESET FILTERS
    // ------------------------------------

    function resetFilters() {

        selectedCategory = "ALL";

        helpSearch.value = "";

        clearHelpSearch.classList.remove("visible");

        categoryCards.forEach(card => {
            card.classList.remove("active");
        });

        renderFAQs();

    }


    resetHelpFilter.addEventListener("click", resetFilters);

    clearHelpFilters.addEventListener("click", resetFilters);


    // ------------------------------------
    // 8. INITIAL LOAD
    // ------------------------------------

    renderFAQs();

});
