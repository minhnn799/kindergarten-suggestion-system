// public/js/edit-user.js or static/js/edit-user.js (depending on your project structure)

// Hàm kiểm tra role khi gửi form
document.getElementById("editUserForm").onsubmit = function (event) {
    // Kiểm tra xem có checkbox nào được chọn không
    var roleCheckboxes = document.getElementsByName("roleIds");
    var isChecked = false;

    for (var i = 0; i < roleCheckboxes.length; i++) {
        if (roleCheckboxes[i].checked) {
            isChecked = true;
            break;
        }
    }

    // Nếu không chọn role nào, hiển thị thông báo lỗi
    if (!isChecked) {
        document.getElementById("roleError").style.display = "block";
        event.preventDefault(); // Ngừng gửi form
    } else {
        document.getElementById("roleError").style.display = "none"; // Ẩn thông báo lỗi nếu có role được chọn
    }
}