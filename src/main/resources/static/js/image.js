document.addEventListener("DOMContentLoaded", function () {
    const fileUpload = document.getElementById('fileUpload');
    const previewContainer = document.getElementById('previewContainer');
    const addImageBox = document.getElementById("addImageBox");
    let uploadedImages = [];
    let coverImage = null;

    addImageBox.addEventListener("click", () => fileUpload.click());

    fileUpload.addEventListener("change", function (event) {
        const file = event.target.files[0];
        if (file && file.type.startsWith("image/")) {
            const reader = new FileReader();
            reader.onload = function (e) {
                if (uploadedImages.length >= 5) return;

                const result = e.target.result;
                uploadedImages.push(result);

                const imgContainer = document.createElement("div");
                imgContainer.classList.add("image-box");
                imgContainer.draggable = true;

                const img = document.createElement("img");
                img.src = result;
                img.onclick = function () {
                    document.querySelectorAll(".image-box").forEach(box => box.classList.remove("cover-image"));
                    imgContainer.classList.add("cover-image");
                    coverImage = result;
                };

                const deleteBtn = document.createElement("button");
                deleteBtn.classList.add("delete-btn");
                deleteBtn.textContent = "×";

                deleteBtn.onclick = function () {
                    const index = uploadedImages.indexOf(result);
                    if (index !== -1) {
                        uploadedImages.splice(index, 1);
                        previewContainer.removeChild(imgContainer);
                        if (uploadedImages.length < 5) addImageBox.style.display = "flex";
                        if (coverImage === result) coverImage = null;
                    }
                };

                imgContainer.appendChild(img);
                imgContainer.appendChild(deleteBtn);
                previewContainer.insertBefore(imgContainer, addImageBox);

                if (uploadedImages.length >= 5) addImageBox.style.display = "none";

                if (uploadedImages.length === 1) {
                    imgContainer.classList.add("cover-image");
                    coverImage = result;
                }
            };
            reader.readAsDataURL(file);
        }
    });

    document.getElementById("save-draft").addEventListener("click", function () {
        document.getElementById("statusField").value = "1";
        document.getElementById('addSchoolForm').submit();
    });

    document.getElementById("submit-btn").addEventListener("click", function () {
        document.getElementById("statusField").value = "2";
        document.getElementById('addSchoolForm').submit();
    });
});
