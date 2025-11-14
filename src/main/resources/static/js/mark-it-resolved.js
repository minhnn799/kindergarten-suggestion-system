document.addEventListener('DOMContentLoaded', function () {
    // Event listener to open the popup when the "Mark it resolved" button is clicked
    const trigger = document.getElementById('popup-resolve-success');
    const showSuccess = trigger?.dataset.success === 'true';

    if(showSuccess) {
        $('#ResolveSuccessModal').modal('show');
    }
    document.getElementById('openPopupBtn').addEventListener('click', function () {
        var responseText = document.querySelector('textarea[name="response"]').value;

        // Check if the response textarea is empty
        if (!responseText.trim()) {
            // Show the custom warning popup if the response is empty
            document.getElementById('responsePopup').style.display = 'flex';  // Show the custom popup
        } else {
            document.getElementById('popup').style.display = 'flex';  // Show the confirmation popup
        }
    });

    // Event listener to close the popup when "No. Take me back!" button is clicked
    document.getElementById('closePopup')?.addEventListener('click', (event) => {
        event.preventDefault(); // Prevent form submission
        document.getElementById('popup').style.display = 'none';  // Hide the popup
    });

    // Event listener to close the custom warning popup when "Close" button is clicked
    document.getElementById('closeWarningPopup').addEventListener('click', function () {
        document.getElementById('responsePopup').style.display = 'none';  // Hide the custom warning popup
    });

    // Event listener to trigger the action (e.g., mark request resolved) when "Yes" is clicked
    document.getElementById('confirmAction').addEventListener('click', function () {
        // Action: Mark the request as resolved (this can be a backend call or just a console log)
        console.log('Request marked as resolved');

        // Close the popup after the action is triggered
        document.getElementById('popup').style.display = 'none';
    });


});
