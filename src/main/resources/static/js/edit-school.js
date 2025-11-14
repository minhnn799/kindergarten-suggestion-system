document.addEventListener("DOMContentLoaded", function () {
    console.log("Loading cities...");
    loadCities(); // Load cities on page load

    const fileUpload = document.getElementById('file-upload');
    const previewContainer = document.getElementById('image-preview-container');
    const statusField = document.getElementById("statusField");
    const submitButton = document.querySelector(".submit");
    let uploadedImages = []; // Store base64 hashes of the uploaded images
    let defaultImage = document.querySelectorAll(".img-thumbnail")


    async function processImages() {
        const dataPromises = [];
        let index = 0;

        for (const image of defaultImage) {
            const data = {
                preview: image.src,
                file: await saveImage(image.src),  // Chờ kết quả từ saveImage
            };

            const div = document.createElement('div');
            div.style.position = 'relative';

            // Tạo thẻ img
            const img = document.createElement('img');
            img.alt = 'School Image';
            img.classList.add('img-thumbnail');
            img.src = data.preview;  // Giả lập đường dẫn hình ảnh

            // Tạo nút delete
            const button = document.createElement('button');
            button.type = 'button';
            button.classList.add('btn', 'btn-danger', `deletebtn_${index}`);
            button.style.padding = '1px 6px';
            button.style.position = 'absolute';
            button.style.top = '10px';
            button.style.right = '10px';
            button.textContent = 'X';

            // Dùng closure để "bắt" giá trị của index
            button.addEventListener('click', (function (indexCopy) {
                return function () {
                    // Xóa hình ảnh khỏi mảng uploadedImages
                    uploadedImages.splice(indexCopy, 1);
                    // Xóa div chứa hình ảnh khỏi DOM
                    updateFileInput()
                    div.remove();
                };
            })(index));  // Truyền index vào closure

            // Thêm thẻ img và nút vào div
            div.appendChild(img);
            div.appendChild(button);

            // Thêm div vào container
            document.querySelector(".existing-images").appendChild(div);
            uploadedImages.push(data);

            index++;
        }
        updateFileInput()
    }


    function handleClickDelete(index) {
        console.log(index);
    }

    async function saveImage(imageUrl) {
        // Lấy ảnh từ URL
        const response = await fetch(imageUrl);
        const blob = await response.blob();  // Chuyển đổi ảnh thành Blob

        // Tạo tên file ngẫu nhiên
        const fileName = generateRandomFileName();

        // Ở đây bạn có thể lưu Blob vào một nơi nào đó, ví dụ như lưu vào cơ sở dữ liệu hoặc hệ thống lưu trữ của bạn
        return blob;
    }

    function generateRandomFileName() {
        const randomString = Math.random().toString(36).substring(2, 15);
        return `image_${randomString}.jpg`;  // Tạo tên file ngẫu nhiên
    }

    processImages();  // Gọi hàm xử lý ảnh


    fileUpload.addEventListener('change', handleUpload);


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
                    const div = document.createElement('div');
                    div.style.position = 'relative';

                    // Tạo thẻ img
                    const img = document.createElement('img');
                    img.alt = 'School Image';
                    img.classList.add('img-thumbnail');
                    img.src = preview;  // Giả lập đường dẫn hình ảnh

                    // Tạo nút delete
                    const button = document.createElement('button');
                    button.type = 'button';
                    button.classList.add('btn', 'btn-danger', `deletebtn`);
                    button.style.padding = '1px 6px';
                    button.style.position = 'absolute';
                    button.style.top = '10px';
                    button.style.right = '10px';
                    button.textContent = 'X';
                    let index = uploadedImages.length - 1;
                    // Dùng closure để "bắt" giá trị của index
                    button.addEventListener('click', (function (indexCopy) {
                        return function () {
                            console.log(indexCopy);
                            // Xóa hình ảnh khỏi mảng uploadedImages
                            uploadedImages.splice(indexCopy, 1);
                            // Xóa div chứa hình ảnh khỏi DOM
                            updateFileInput()
                            div.remove();
                        };
                    })(index)); // Truyền index vào closure

                    // Thêm thẻ img và nút vào div
                    div.appendChild(img);
                    div.appendChild(button);

                    // Thêm div vào container
                    document.querySelector(".existing-images").appendChild(div);
                    // Hiển thị ảnh preview
                    updateFileInput()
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


// 📂 Hàm cập nhật lại thẻ <input type="file">
    function updateFileInput() {
        const dataTransfer = new DataTransfer(); // Tạo DataTransfer mới
        console.log(uploadedImages);

        uploadedImages.forEach(imgObj => {
            // Giả sử imgObj.file là một Blob, ta cần chuyển Blob thành File
            const fileName = generateRandomFileName();  // Tạo tên ngẫu nhiên cho file
            const file = new File([imgObj.file], fileName, {type: imgObj.file.type});

            // Thêm file vào DataTransfer
            dataTransfer.items.add(file);
        });

        console.log(dataTransfer.files);

        // Gán các file vào input file
        document.getElementById('file-upload').files = dataTransfer.files;
    }


    // // Show image preview when files are selected
    // if (fileUpload) {
    //     fileUpload.addEventListener('change', function (event) {
    //         console.log('File upload event triggered');
    //         const files = event.target.files;
    //         console.log('Number of files selected: ', files.length);
    //
    //         for (let i = 0; i < files.length; i++) {
    //             const file = files[i];
    //             console.log('Processing file: ', file.name);
    //
    //             if (file && file.type.startsWith('image/')) {
    //                 const reader = new FileReader();
    //
    //                 reader.onload = function (e) {
    //                     const result = e.target.result;
    //
    //                     // Check if image is already uploaded by comparing the base64 hash
    //                     if (uploadedImages.includes(result)) {
    //                         console.log('Image already uploaded, skipping...');
    //                         return; // Skip if duplicate
    //                     }
    //
    //                     // If image is new, display it
    //                     uploadedImages.push(result); // Store the image base64
    //
    //                     const imgContainer = document.createElement('div');
    //                     imgContainer.style.position = 'relative';
    //
    //                     const img = document.createElement('img');
    //                     img.src = result;  // Set image source to base64
    //
    //                     const deleteBtn = document.createElement('button');
    //                     deleteBtn.classList.add('delete-btn');
    //                     deleteBtn.textContent = 'X';
    //
    //                     deleteBtn.onclick = function () {
    //                         const index = uploadedImages.indexOf(result);
    //                         if (index !== -1) {
    //                             uploadedImages.splice(index, 1); // Remove image from list
    //                         }
    //                         previewContainer.removeChild(imgContainer); // Remove image from the preview container
    //                     };
    //
    //                     imgContainer.appendChild(img);
    //                     imgContainer.appendChild(deleteBtn);
    //                     previewContainer.appendChild(imgContainer);
    //                 };
    //
    //                 reader.onerror = function (error) {
    //                     console.error('Error reading file:', error);
    //                 };
    //
    //                 reader.readAsDataURL(file); // Convert the file to base64 string
    //             } else {
    //                 console.log('Selected file is not an image: ', file.name);
    //             }
    //         }
    //
    //         // Reset file input after reading files
    //         // fileUpload.value = null; // Clear file input
    //     });
    // } else {
    //     console.error('File upload input element not found');
    // }

    // Load Cities from API
    function loadCities() {
        console.log("🔍 Fetching cities...");
        fetch("http://localhost:8080/kss/owner/school/cities")
            .then(response => response.json())
            .then(data => {
                console.log("✅ Cities fetched:", data);

                let cityDropdown = document.querySelector("[name='cityProvinceId']");

                // Add options dynamically
                data.forEach(city => {
                    let option = document.createElement("option");
                    option.value = city.id;
                    option.textContent = city.cityProvinceName;

                    // Check if the current city is already selected (based on the model value)
                    if (city.id === parseInt(cityDropdown.getAttribute('data-selected-id'))) {
                        option.selected = true;  // Make this option selected if it matches the existing value
                    }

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
            fetch(window.location.origin + `/kss/owner/school/districts/${cityId}`)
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
            fetch(window.location.origin + `/kss/owner/school/wards/${districtId}`)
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
});