let currentSchoolId = null;

function openCounselingModal(button) {
    currentSchoolId = button.getAttribute("data-school-id");
    document.getElementById("counselingModal").style.display = "block";
}


function closeCounselingModal() {
    document.getElementById("counselingModal").style.display = "none";
}
