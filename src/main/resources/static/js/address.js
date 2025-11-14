document.addEventListener("DOMContentLoaded", function () {
    console.log("Loading cities...");
    loadCities(); // Load cities on page load
    loadSchoolTypes();
    loadEducationMethods();
    loadChildAges();

    const fileUpload = document.getElementById('file-upload');
    const previewContainer = document.getElementById('image-preview-container');
    const statusField = document.getElementById("statusField");
    const saveDraftButton = document.querySelector(".save-draft");
    const submitButton = document.querySelector(".submit");
    let uploadedImages = []; // Store base64 hashes of the uploaded images

    // When the Save Draft button is clicked
    document.getElementById("save-draft").addEventListener("click", function () {
        statusField.value = "1"; // Set status to 'Saved' (ID = 1)
        document.getElementById('addSchoolForm').submit(); // Submit the form
    });

// When the Submit button is clicked
    document.getElementById("submit-btn").addEventListener("click", function () {
        statusField.value = "2"; // Set status to 'Submitted' (ID = 2)
        document.getElementById('addSchoolForm').submit(); // Submit the form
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
    function loadCities() {
        console.log("🔍 Fetching cities...");
        fetch("http://localhost:8080/kss/school/cities")
            .then(response => response.json())
            .then(data => {
                console.log("✅ Cities fetched:", data);

                let cityDropdown = document.querySelector("[name='cityProvinceId']");
                cityDropdown.innerHTML = '<option value="">Select a city</option>'; // Reset dropdown

                data.forEach(city => {
                    let option = document.createElement("option");
                    option.value = city.id;
                    option.textContent = city.cityProvinceName;
                    cityDropdown.appendChild(option);
                });
            })
            .catch(error => {
                console.error("❌ Error fetching cities:", error);
                alert("Failed to load cities. Check console for details.");
            });
    }

    // Load Districts based on selected City
    document.querySelector("[name='cityProvinceId']").addEventListener("change", function () {
        let cityId = this.value;
        let districtDropdown = document.querySelector("[name='districtId']");
        let wardDropdown = document.querySelector("[name='wardId']");

        districtDropdown.innerHTML = '<option value="">Select a district</option>';
        wardDropdown.innerHTML = '<option value="">Select a ward</option>';
        districtDropdown.disabled = true;
        wardDropdown.disabled = true;

        if (cityId) {
            fetch(window.location.origin + `/kss/school/districts/${cityId}`)
                .then(response => response.json())
                .then(data => {
                    districtDropdown.disabled = false;
                    data.forEach(district => {
                        districtDropdown.innerHTML += `<option value="${district.id}">${district.districtName}</option>`;
                    });
                })
                .catch(error => console.error("Error loading districts:", error));
        }
    });

    // Load Wards based on selected District
    document.querySelector("[name='districtId']").addEventListener("change", function () {
        let districtId = this.value;
        let wardDropdown = document.querySelector("[name='wardId']");

        wardDropdown.innerHTML = '<option value="">Select a ward</option>';
        wardDropdown.disabled = true;

        if (districtId) {
            fetch(window.location.origin + `/kss/school/wards/${districtId}`)
                .then(response => response.json())
                .then(data => {
                    wardDropdown.disabled = false;
                    data.forEach(ward => {
                        wardDropdown.innerHTML += `<option value="${ward.id}">${ward.wardName}</option>`;
                    });
                })
                .catch(error => console.error("Error loading wards:", error));
        }
    });

    // Load School Types
    function loadSchoolTypes() {
        console.log("🔍 Fetching school types...");
        fetch("/kss/school/types")
            .then(response => response.json())
            .then(data => {
                console.log("✅ School Types fetched:", data);
                let typeDropdown = document.querySelector("[name='typeId']");
                typeDropdown.innerHTML = '<option value="">Select a category...</option>';
                data.forEach(type => {
                    let option = document.createElement("option");
                    option.value = type.id;
                    option.textContent = type.typeName;
                    typeDropdown.appendChild(option);
                });
            })
            .catch(error => console.error("❌ Error fetching school types:", error));
    }

    // Load Education Methods
    function loadEducationMethods() {
        console.log("🔍 Fetching education methods...");
        fetch("/kss/school/methods")
            .then(response => response.json())
            .then(data => {
                console.log("✅ Education Methods fetched:", data);
                let methodDropdown = document.querySelector("[name='methodId']");
                methodDropdown.innerHTML = '<option value="">Select a category...</option>';
                data.forEach(method => {
                    let option = document.createElement("option");
                    option.value = method.id;
                    option.textContent = method.methodName;
                    methodDropdown.appendChild(option);
                });
            })
            .catch(error => console.error("❌ Error fetching education methods:", error));
    }

    // Load Child Age Groups
    function loadChildAges() {
        console.log("🔍 Fetching child age groups...");
        fetch("/kss/school/child-ages")
            .then(response => response.json())
            .then(data => {
                console.log("✅ Child Age Groups fetched:", data);
                let ageDropdown = document.querySelector("[name='selectedChildAgeGroup']");
                ageDropdown.innerHTML = '<option value="">Select a category...</option>';
                data.forEach(age => {
                    let option = document.createElement("option");
                    option.value = age.id;
                    option.textContent = age.childAgeRange;
                    ageDropdown.appendChild(option);
                });
            })
            .catch(error => console.error("❌ Error fetching child ages:", error));
    }
});




