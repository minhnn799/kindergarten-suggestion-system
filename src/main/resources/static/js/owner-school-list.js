function loadDistricts() {
    let cityId = document.getElementById("filter-city").value;
    let districtSelect = document.getElementById("filter-district");
    let wardSelect = document.getElementById("filter-ward");

    // Clear previous options
    districtSelect.innerHTML = '<option value="">Select District</option>';
    wardSelect.innerHTML = '<option value="">Select Ward</option>';

    if (cityId) {
        // Fetch districts based on selected city
        fetch(`/kss/owner/school/districts/${cityId}`)
            .then(response => response.json())
            .then(data => {
                // Add districts to the dropdown
                data.forEach(district => {
                    let option = new Option(district.districtName, district.id);
                    districtSelect.add(option);
                });
            })
            .catch(error => {
                console.error('Error fetching districts:', error);
                // Optionally show a message to the user that an error occurred
            });
    }
}

function loadWards() {
    let districtId = document.getElementById("filter-district").value;
    let wardSelect = document.getElementById("filter-ward");

    // Clear previous ward options
    wardSelect.innerHTML = '<option value="">Select Ward</option>';

    if (districtId) {
        // Fetch wards based on selected district
        fetch(`/kss/owner/school/wards/${districtId}`)  // Changed from query parameter to path variable
            .then(response => response.json())
            .then(data => {
                // Add wards to the dropdown
                data.forEach(ward => {
                    let option = new Option(ward.wardName, ward.id);
                    wardSelect.add(option);
                });
            })
            .catch(error => {
                console.error('Error fetching wards:', error);
                // Optionally show a message to the user that an error occurred
            });
    }
}

function submitForm() {
    // Reset to the first page (optional, based on your use case)
    document.getElementById("page").value = 0;

    // Submit the form
    document.getElementById("searchForm").submit();
}

function handleCityChange() {
    let citySelect = document.getElementById("filter-city");
    let districtSelect = document.getElementById("filter-district");
    let wardSelect = document.getElementById("filter-ward");

    // If city is selected, enable district, otherwise disable both
    if (citySelect.value === "") {
        districtSelect.disabled = true;
        wardSelect.disabled = true;
        districtSelect.value = "";
        wardSelect.value = "";
    } else {
        districtSelect.disabled = false;
    }
}

function handleDistrictChange() {
    let districtSelect = document.getElementById("filter-district");
    let wardSelect = document.getElementById("filter-ward");

    // If district is selected, enable ward, otherwise disable it
    if (districtSelect.value === "") {
        wardSelect.disabled = true;
        wardSelect.value = "";
    } else {
        wardSelect.disabled = false;
    }
}

// Run the function on page load to set the correct state
document.addEventListener("DOMContentLoaded", function () {
    handleCityChange();
    handleDistrictChange();
    const trigger = document.getElementById("popup-trigger");
    const showSuccess = trigger?.dataset.success === "true";
    const triggerAdd = document.getElementById("popup-trigger-add");
    const addSuccess = triggerAdd?.dataset.success === "true";
    const triggerChangeStatus = document.getElementById("popup-change-status-success");
    const showStatusSuccess = triggerChangeStatus?.dataset.success === "true";

    if (showSuccess) {
        $('#editSuccessModal').modal('show');
    }

    if (addSuccess) {
        $('#addSuccessModal').modal('show');
    }

    if(showStatusSuccess) {
        $('#changeStatusSuccessModal').modal('show');
    }
});
