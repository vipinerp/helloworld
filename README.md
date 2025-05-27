# Shift Scheduler Application

A simple web application for managing employee shifts. This application allows users to view, add, edit, and delete shifts through a web interface.

## Features

- **View Shifts:** Display all scheduled shifts in a clear, tabular format.
- **Add Shifts:** Add new shifts with employee name, start time, and end time.
- **Edit Shifts:** Modify the details of existing shifts.
- **Delete Shifts:** Remove shifts that are no longer needed.
- **Responsive UI:** Basic responsiveness for usability on different screen sizes.

## Setup and Installation

These instructions will guide you through setting up the application on your local machine.

1.  **Clone the Repository (if applicable):**
    If you have cloned this repository, navigate to the project's root directory.

2.  **Create a Python Virtual Environment:**
    It's highly recommended to use a virtual environment to manage project dependencies.

    ```bash
    # For Windows
    python -m venv venv
    .\venv\Scripts\activate

    # For macOS and Linux
    python3 -m venv venv
    source venv/bin/activate
    ```

3.  **Install Dependencies:**
    Currently, the application relies on Flask.

    ```bash
    pip install Flask
    ```
    *Note: If the application is extended in the future to include a database or other libraries, additional dependencies will need to be installed.*

## Running the Application

Once the setup is complete, you can run the Flask development server:

1.  **Ensure your virtual environment is activated.**
2.  **Navigate to the project's root directory** (if you aren't already there).
3.  **Run the application using the following command:**

    ```bash
    python app/main.py
    ```

4.  **Access the Application:**
    Open your web browser and go to:
    [http://127.0.0.1:5000/](http://127.0.0.1:5000/)

    The application runs in debug mode by default, which will automatically reload changes and provide debugging information in the browser if errors occur.

## Project Structure

A brief overview of the key files and directories:

-   `app/`
    -   `main.py`: The main Flask application file. It contains the Python code for the backend logic, API endpoints, and serves the HTML templates.
    -   `templates/`: This directory holds the HTML templates.
        -   `index.html`: The main page of the application, containing the structure for displaying shifts and the forms for interaction.
    -   `static/`: This directory contains static files like CSS stylesheets.
        -   `style.css`: Provides the styling for the application's frontend.
-   `README.md`: This file, providing information about the project.
-   `venv/` (typically): Directory for the Python virtual environment (if created as per instructions). This is usually added to `.gitignore`.

---

This README provides a good starting point for users and developers looking to understand and run the Shift Scheduler application.
