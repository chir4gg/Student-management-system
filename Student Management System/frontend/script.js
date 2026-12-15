const studentForm = document.getElementById("studentForm");

const message = document.getElementById("message");

studentForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    message.innerText = "Calculating result...";

    // Get student details
    const name = document.getElementById("name").value.trim();

    const roll = document.getElementById("roll").value;

    const subject1 = document.getElementById("subject1").value;

    const subject2 = document.getElementById("subject2").value;

    const subject3 = document.getElementById("subject3").value;


    // Validate input
    if (!name || !roll || subject1 === "" ||
        subject2 === "" || subject3 === "") {

        message.innerText = "Please fill all fields.";

        return;
    }

    const marks = [subject1, subject2, subject3].map(Number);

    if (marks.some(mark =>
        !Number.isInteger(mark) || mark < 0 || mark > 100
    )) {

        message.innerText = "Enter marks between 0 and 100.";

        return;
    }


    // Prepare data
    const formData = new URLSearchParams();

    formData.append("name", name);
    formData.append("roll", roll);

    formData.append("subject1", subject1);
    formData.append("subject2", subject2);
    formData.append("subject3", subject3);


    try {

        // Send data to Java backend
        const response = await fetch(
            "http://localhost:8080/student",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },

                body: formData
            }
        );


        const student = await response.json();

        if (!response.ok) {
            throw new Error(student.error || "Something went wrong.");
        }


        // UPDATE EXISTING RESULT CARD

        document.getElementById("total").innerText =
            student.total + " / 300";

        document.getElementById("percentage").innerText =
            student.percentage.toFixed(2) + "%";

        document.getElementById("resultRoll").innerText =
            student.roll;

        document.getElementById("status").innerText =
            student.result;

        document.getElementById("summary").innerText =
            "Result generated for " + student.name;


        // PASS / FAIL styling

        const status = document.getElementById("status");

        status.classList.remove("pass", "fail");

        status.classList.add(
            student.result === "PASS" ? "pass" : "fail"
        );


        message.innerText = "Result generated successfully!";

    }

    catch (error) {

        message.innerText = error.message;

        console.error("Backend Error:", error);

    }

});