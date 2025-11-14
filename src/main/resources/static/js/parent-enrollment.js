
document.addEventListener("DOMContentLoaded", function () {

    const trigger = document.getElementById("popup-enroll-review");
    const showPopup = trigger?.dataset.sucess === "true";

    if(showPopup){
        $('#enrollStatusSuccessModal').modal('show');
    }

});