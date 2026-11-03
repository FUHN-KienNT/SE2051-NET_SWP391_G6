(() => {
    const course = document.getElementById("filterCourse");
    const module = document.getElementById("filterModule");
    if (!course || !module) {
        return;
    }

    const filterModules = clearInvalidSelection => {
        const selectedCourse = course.value;
        Array.from(module.options).forEach(option => {
            if (!option.dataset.courseId) {
                option.disabled = false;
                return;
            }
            option.disabled = Boolean(selectedCourse)
                && option.dataset.courseId !== selectedCourse;
        });

        const selectedOption = module.options[module.selectedIndex];
        if (clearInvalidSelection && selectedOption && selectedOption.disabled) {
            module.value = "";
        }
    };

    course.addEventListener("change", () => filterModules(true));
    filterModules(false);
})();
