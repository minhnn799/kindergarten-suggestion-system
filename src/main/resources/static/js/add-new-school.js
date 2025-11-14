document.addEventListener("DOMContentLoaded", function () {
    console.log("Loading cities...");
    loadCities(); // Load cities on page load
    loadSchoolTypes();
    loadEducationMethods();
    loadChildAges();
    loadSavedAddressData();

    const fileUpload = document.getElementById('file-upload');
    const previewContainer = document.getElementById('image-preview-container');
    const statusField = document.getElementById("statusField");
    const saveDraftButton = document.querySelector(".save-draft");
    const submitButton = document.querySelector(".submit");
    let uploadedImages = []; // Store base64 hashes of the uploaded images

    // // When the Save Draft button is clicked
    // document.getElementById("save-draft").addEventListener("click", function () {
    //     statusField.value = "1"; // Set status to 'Saved' (ID = 1)
    //     document.getElementById('addSchoolForm').submit(); // Submit the form
    // });

    // When the Submit button is clicked
    document.getElementById("submit-btn").addEventListener("click", function (event) {
        statusField.value = "2"; // Set status to 'Submitted' (ID = 2)
        document.getElementById('addSchoolForm').submit(); // Submit the form after the popup
    });

    document.getElementById("upload-btn").addEventListener("click", function () {
        fileUpload.click();
    });

    // onchange khi upload file
    fileUpload.addEventListener('change', handleUpload);

    // handle upload
    function handleUpload(event) {
        const files = event.target.files;
        const dataTransfer = new DataTransfer(); // Đối tượng chứa tất cả file

        for (let i = 0; i < files.length; i++) {
            const file = files[i];

            if (file && file.type.startsWith('image/')) {
                const reader = new FileReader();

                reader.onload = function (e) {
                    const preview = e.target.result; // Base64 preview

                    // Kiểm tra ảnh trùng (dựa vào base64 preview)
                    if (uploadedImages.some(img => img.preview === preview)) {
                        console.log('Image already uploaded, skipping...');
                        return; // Nếu trùng thì bỏ qua
                    }

                    // Thêm ảnh mới vào danh sách
                    uploadedImages.push({file, preview});

                    // Cập nhật danh sách file vào input
                    updateFileInput();

                    // Hiển thị ảnh preview
                    displayPreview(preview, file);
                };

                reader.onerror = function (error) {
                    console.error('Error reading file:', error);
                };

                reader.readAsDataURL(file); // Đọc file thành base64 để hiển thị preview
            } else {
                console.log('Selected file is not an image: ', file.name);
            }
        }
    }

// 🖼️ Hàm hiển thị ảnh preview và nút xóa
    function displayPreview(preview, file) {
        const imgContainer = document.createElement('div');
        imgContainer.style.position = 'relative';

        const img = document.createElement('img');
        img.src = preview;

        const deleteBtn = document.createElement('button');
        deleteBtn.classList.add('delete-btn');
        deleteBtn.textContent = 'X';

        // Xóa ảnh khi bấm nút X
        deleteBtn.onclick = function () {
            uploadedImages = uploadedImages.filter(img => img.preview !== preview);
            imgContainer.remove();
            updateFileInput();
        };
        imgContainer.appendChild(img);
        imgContainer.appendChild(deleteBtn);
        previewContainer.appendChild(imgContainer);
    }

// 📂 Hàm cập nhật lại thẻ <input type="file">
    function updateFileInput() {
        const dataTransfer = new DataTransfer();
        uploadedImages.forEach(imgObj => dataTransfer.items.add(imgObj.file));
        console.log(dataTransfer.items);
        document.getElementById('file-upload').files = dataTransfer.files;
    }


    // function handleUpload  (event) {
    //     const files = event.target.files;
    //     for (let i = 0; i < files.length; i++) {
    //         const file = files[i];
    //         if (file && file.type.startsWith('image/')) {
    //             const reader = new FileReader();
    //             reader.onload = function (e) {
    //                 const result = e.target.result;
    //
    //                 // Check if image is already uploaded by comparing the base64 hash
    //                 if (uploadedImages.includes(result)) {
    //                     console.log('Image already uploaded, skipping...');
    //                     return; // Skip if duplicate
    //                 }
    //                 // If image is new, display it
    //                 uploadedImages.push(result); // Store the image base64
    //
    //                 const dataTransfer = new DataTransfer();
    //                 let fileArr = []
    //                 if(uploadedImages.length > 0) {
    //                     uploadedImages.forEach((item) => {
    //                         let fileitem = base64ToFile(item);
    //                         console.log("fileItem",fileitem);
    //                         fileArr.push(fileitem);
    //                     })
    //                 }
    //                 console.log(fileArr)
    //
    //                 dataTransfer.files = [...fileArr, file];
    //
    //                 console.log(dataTransfer.files)
    //                 fileUpload.files = dataTransfer.files;
    //
    //
    //                 const imgContainer = document.createElement('div');
    //                 imgContainer.style.position = 'relative';
    //                 const img = document.createElement('img');
    //                 img.src = result;  // Set image source to base64
    //
    //                 const deleteBtn = document.createElement('button');
    //                 deleteBtn.classList.add('delete-btn');
    //                 deleteBtn.textContent = 'X';
    //
    //                 deleteBtn.onclick = function () {
    //                     const index = uploadedImages.indexOf(result);
    //                     if (index !== -1) {
    //                         uploadedImages.splice(index, 1); // Remove image from list
    //                     }
    //                     previewContainer.removeChild(imgContainer); // Remove image from the preview container
    //                 };
    //
    //                 imgContainer.appendChild(img);
    //                 imgContainer.appendChild(deleteBtn);
    //                 previewContainer.appendChild(imgContainer);
    //             };
    //
    //             reader.onerror = function (error) {
    //                 console.error('Error reading file:', error);
    //             };
    //
    //             reader.readAsDataURL(file); // Convert the file to base64 string
    //         } else {
    //             console.log('Selected file is not an image: ', file.name);
    //         }
    //     }

    // Reset file input after reading files
    // fileUpload.value = null; // Clear file input
    // }

    // Load Cities from API
    // City dropdown change event
    document.querySelector("[name='cityProvinceId']").addEventListener("change", function () {
        const cityId = this.value;
        sessionStorage.setItem('cityProvinceId', cityId); // Save selected city to sessionStorage
        resetDistrictAndWard(); // Reset both district and ward dropdowns when city is changed
        loadDistricts(cityId); // Load districts based on selected city
    });

    // District dropdown change event
    document.querySelector("[name='districtId']").addEventListener("change", function () {
        const districtId = this.value;
        sessionStorage.setItem('districtId', districtId); // Save selected district to sessionStorage
        resetWard();
        loadWards(districtId); // Load wards based on selected district
    });

    // Ward dropdown change event
    document.querySelector("[name='wardId']").addEventListener("change", function () {
        const wardId = this.value;
        sessionStorage.setItem('wardId', wardId); // Save selected ward to sessionStorage
    });

    // Function to load cities
    function loadCities() {
        console.log("🔍 Fetching cities...");
        fetch("http://localhost:8080/kss/owner/school/cities")
            .then(response => response.json())
            .then(data => {
                console.log("✅ Cities fetched:", data);
                let cityDropdown = document.querySelector("[name='cityProvinceId']");
                cityDropdown.innerHTML = '<option value="">Select a city</option>'; // Reset dropdown

                // Load options dynamically
                data.forEach(city => {
                    let option = document.createElement("option");
                    option.value = city.id;
                    option.textContent = city.cityProvinceName;
                    cityDropdown.appendChild(option);
                });

                // After cities are loaded, load the saved city from sessionStorage
                const savedCityId = sessionStorage.getItem('cityProvinceId');
                if (savedCityId) {
                    cityDropdown.value = savedCityId; // Set the saved city as selected
                    loadDistricts(savedCityId); // Load districts based on the saved city
                }
            })
            .catch(error => {
                console.error("❌ Error fetching cities:", error);
                alert("Failed to load cities. Check console for details.");
            });
    }

    // Function to load districts based on city selection
    function loadDistricts(cityId) {
        const districtDropdown = document.querySelector("[name='districtId']");
        const wardDropdown = document.querySelector("[name='wardId']");

        districtDropdown.innerHTML = '<option value="">Select a district</option>';
        wardDropdown.innerHTML = '<option value="">Select a ward</option>';

        districtDropdown.disabled = true;
        wardDropdown.disabled = true;

        if (cityId) {
            fetch(window.location.origin + `/kss/owner/school/districts/${cityId}`)
                .then(response => response.json())
                .then(data => {
                    districtDropdown.disabled = false;
                    data.forEach(district => {
                        const option = document.createElement("option");
                        option.value = district.id;
                        option.textContent = district.districtName;
                        districtDropdown.appendChild(option);
                    });

                    // After districts are loaded, load the saved district from sessionStorage
                    const savedDistrictId = sessionStorage.getItem('districtId');
                    if (savedDistrictId) {
                        districtDropdown.value = savedDistrictId; // Set the saved district as selected
                        loadWards(savedDistrictId); // Load wards based on saved district
                    }
                })
                .catch(error => console.error("Error loading districts:", error));
        }
    }

    // Function to load wards based on district selection
    function loadWards(districtId) {
        const wardDropdown = document.querySelector("[name='wardId']");
        wardDropdown.innerHTML = '<option value="">Select a ward</option>';
        wardDropdown.disabled = true;

        if (districtId) {
            fetch(window.location.origin + `/kss/owner/school/wards/${districtId}`)
                .then(response => response.json())
                .then(data => {
                    wardDropdown.disabled = false;
                    data.forEach(ward => {
                        const option = document.createElement("option");
                        option.value = ward.id;
                        option.textContent = ward.wardName;
                        wardDropdown.appendChild(option);
                    });

                    // After wards are loaded, load the saved ward from sessionStorage
                    const savedWardId = sessionStorage.getItem('wardId');
                    if (savedWardId) {
                        wardDropdown.value = savedWardId; // Set the saved ward as selected
                    }
                })
                .catch(error => console.error("Error loading wards:", error));
        }
    }

    // Function to reset district and ward dropdowns when city is changed
    function resetDistrictAndWard() {
        const districtDropdown = document.querySelector("[name='districtId']");
        const wardDropdown = document.querySelector("[name='wardId']");

        sessionStorage.removeItem('districtId');
        sessionStorage.removeItem('wardId');
        // Reset district dropdown to placeholder
        districtDropdown.innerHTML = '<option value="">Select a district</option>';
        wardDropdown.innerHTML = '<option value="">Select a ward</option>';

        districtDropdown.disabled = true;
        wardDropdown.disabled = true;
    }

    function resetWard() {
        const wardDropdown = document.querySelector("[name='wardId']");

        sessionStorage.removeItem('wardId');
        // Reset district dropdown to placeholder
        wardDropdown.innerHTML = '<option value="">Select a ward</option>';

        wardDropdown.disabled = true;
    }

    // Function to load saved address data from sessionStorage
    function loadSavedAddressData() {
        const savedCityId = sessionStorage.getItem('cityProvinceId');
        const savedDistrictId = sessionStorage.getItem('districtId');
        const savedWardId = sessionStorage.getItem('wardId');

        // Set saved city, district, and ward values if they exist in sessionStorage
        if (savedCityId) {
            document.querySelector("[name='cityProvinceId']").value = savedCityId;
            loadDistricts(savedCityId); // Load districts based on saved city

            // After loading districts, set saved district value
            if (savedDistrictId) {
                document.querySelector("[name='districtId']").value = savedDistrictId;
                loadWards(savedDistrictId); // Load wards based on saved district
            }

            // After loading wards, set saved ward value
            if (savedWardId) {
                document.querySelector("[name='wardId']").value = savedWardId;
            }
        }
    }


    // Load School Types
    function loadSchoolTypes() {
        console.log("🔍 Fetching school types...");
        fetch("/kss/owner/school/types")
            .then(response => response.json())
            .then(data => {
                console.log("✅ School Types fetched:", data);
                let typeDropdown = document.querySelector("[name='typeId']");
                typeDropdown.innerHTML = '<option value="">Select a category...</option>'; // Reset dropdown options

                // Load options dynamically
                data.forEach(type => {
                    let option = document.createElement("option");
                    option.value = type.id;
                    option.textContent = type.typeName;
                    // If the saved value in sessionStorage matches the current type.id, set it as selected
                    const savedValue = sessionStorage.getItem("typeId");
                    if (savedValue && savedValue == type.id) {
                        option.selected = true; // Select the option if it matches the saved value
                    }
                    typeDropdown.appendChild(option);
                });
            })
            .catch(error => console.error("❌ Error fetching school types:", error));
    }

// Save the selected value to sessionStorage when the user selects a value
    document.querySelector("[name='typeId']").addEventListener("change", function () {
        sessionStorage.setItem("typeId", this.value);
    });

    // Load Education Methods
    // Load Education Methods
    function loadEducationMethods() {
        console.log("🔍 Fetching education methods...");
        fetch("/kss/owner/school/methods")
            .then(response => response.json())
            .then(data => {
                console.log("✅ Education Methods fetched:", data);
                let methodDropdown = document.querySelector("[name='methodId']");
                methodDropdown.innerHTML = '<option value="">Select a category...</option>'; // Reset dropdown options

                // Load options dynamically
                data.forEach(method => {
                    let option = document.createElement("option");
                    option.value = method.id;
                    option.textContent = method.methodName;
                    // If the saved value in sessionStorage matches the current method.id, set it as selected
                    const savedMethod = sessionStorage.getItem("methodId");
                    if (savedMethod && savedMethod == method.id) {
                        option.selected = true; // Select the option if it matches the saved value
                    }
                    methodDropdown.appendChild(option);
                });
            })
            .catch(error => console.error("❌ Error fetching education methods:", error));
    }

    document.querySelector("[name='methodId']").addEventListener("change", function () {
        sessionStorage.setItem("methodId", this.value);
    });

    // Load Child Age Groups
    function loadChildAges() {
        console.log("🔍 Fetching child age groups...");
        fetch("/kss/owner/school/child-ages")
            .then(response => response.json())
            .then(data => {
                console.log("✅ Child Age Groups fetched:", data);
                let ageDropdown = document.querySelector("[name='selectedChildAgeGroup']");
                ageDropdown.innerHTML = '<option value="">Select a category...</option>'; // Reset dropdown options

                // Load options dynamically
                data.forEach(age => {
                    let option = document.createElement("option");
                    option.value = age.id;
                    option.textContent = age.childAgeRange;
                    // If the saved value in sessionStorage matches the current age.id, set it as selected
                    const savedAge = sessionStorage.getItem("selectedChildAgeGroup");
                    if (savedAge && savedAge == age.id) {
                        option.selected = true; // Select the option if it matches the saved value
                    }
                    ageDropdown.appendChild(option);
                });
            })
            .catch(error => console.error("❌ Error fetching child age groups:", error));
    }

    document.querySelector("[name='selectedChildAgeGroup']").addEventListener("change", function () {
        sessionStorage.setItem("selectedChildAgeGroup", this.value);
    });
});