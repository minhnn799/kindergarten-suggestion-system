function confirmLogout(event) {
    event.preventDefault();
    $('#logoutModal').modal('show');  // Show the modal
    $('#confirmLogoutBtn').on('click', function() {
        sessionStorage.clear();
        sessionStorage.removeItem("currentUser");  // Clear session
        document.getElementById("logoutForm").submit();  // Submit the form
    });
}