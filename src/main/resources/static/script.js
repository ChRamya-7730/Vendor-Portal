document.getElementById('registrationForm').addEventListener('submit', function(e) {
    e.preventDefault(); // Prevent the default form submission

    const formData = {
		name: document.getElementById('name').value,
        email: document.getElementById('email').value,
        password: document.getElementById('password').value,
        mobile: document.getElementById('mobile').value,
        age: document.getElementById('age').value,
        address: document.getElementById('address').value,
        role: document.getElementById('role').value
    };

    fetch('http://localhost:8080/api/register', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json' // Setting the content type to JSON
        },
        body: JSON.stringify(formData) // Convert the form data to JSON
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            alert('Registration Successful!');
        } else if(data.created){
            alert('alraedy registered with this email');
        }
        else{
			alert('Registration failed')
		}
        
    })
    .catch(error => {
        console.error('Error:', error);
    });
});
