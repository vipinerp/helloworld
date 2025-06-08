# cloud_metrics_tracker/tracker.py
"""
Cloud Metrics Tracker
=====================

This script provides a command-line interface (CLI) for collecting, storing,
and viewing weekly operational metrics for various cloud products.

Main Features:
  - **Data Entry**: Collects metrics such as ticket counts, major issues,
    and maintenance task statuses for a predefined list of products.
  - **Data Storage**: Saves the collected weekly metrics into JSON files,
    organized by year and week number (e.g., `metrics_YYYY-WW.json`)
    in the `cloud_metrics_tracker/data/` directory. Each file includes
    a `week_start_date` field.
  - **Data Viewing**: Allows users to list available metric files, select a file,
    and view its contents in a structured format.

Basic Usage:
  Run the script from the command line:
  ```
  python cloud_metrics_tracker/tracker.py
  ```
  This will display a menu with options to enter new metrics, view past
  metrics, or exit the application.

Product List:
  The script tracks metrics for the following products:
  - Nomad V2
  - Azure
  - Azure Shim
  - OpenShift
  - OpenShift on Shim

File Structure:
  - `tracker.py`: This main script file.
  - `data/`: Directory where JSON metric files are stored.
    - `.gitkeep`: Placeholder to ensure the 'data' directory is tracked by Git.

Dependencies:
  - Standard Python libraries: `json`, `datetime`, `os`. No external
    packages are required.
"""

import json
import datetime
import os

# --- Constants ---
PRODUCTS = ["Nomad V2", "Azure", "Azure Shim", "OpenShift", "OpenShift on Shim"]
DATA_DIR = "cloud_metrics_tracker/data" # Defines the directory for storing metrics files.

# --- Input Utility Functions ---

def get_integer_input(prompt_message: str) -> int:
    """
    Safely gets an integer from the user.
    Handles potential ValueError if the input is not a valid number,
    and re-prompts until valid input is given.

    Args:
        prompt_message: The message to display to the user.

    Returns:
        The integer entered by the user.
    """
    while True:
        try:
            user_input = input(prompt_message)
            return int(user_input)
        except ValueError:
            print("Invalid input. Please enter a whole number.")

def get_string_input(prompt_message: str) -> str:
    """
    Safely gets a non-empty string from the user.
    Re-prompts if the input is empty or contains only whitespace.

    Args:
        prompt_message: The message to display to the user.

    Returns:
        The non-empty string entered by the user.
    """
    while True:
        user_input = input(prompt_message).strip() # .strip() removes leading/trailing whitespace
        if user_input:
            return user_input
        else:
            print("Input cannot be empty. Please try again.")

# --- Data Collection Functions ---

def get_major_issues() -> list[dict[str, str]]:
    """
    Prompts the user to enter major issues and their corresponding solutions.
    Allows entering multiple issue/solution pairs. Each pair is stored as a
    dictionary: `{'issue': 'description', 'solution': 'description'}`.

    The user can skip entering issues if there are none for a product,
    or stop adding issues when prompted.

    Returns:
        A list of dictionaries, where each dictionary represents a major
        issue and its solution. Returns an empty list if no issues are entered.
    """
    issues_list = []
    print("Enter major issues and solutions. Press Enter for the issue prompt to skip if none.")
    while True:
        issue = get_string_input("  Enter a major issue (or press Enter to skip if none this iteration): ")
        if not issue and not issues_list: # If first issue is skipped entirely
            break
        if not issue: # If subsequent issue is skipped
            # Confirm if user wants to stop adding issues
            confirm_skip = get_string_input("  No issue entered. Stop adding issues for this product? (y/n): ").lower()
            if confirm_skip == 'y':
                break
            continue # Ask for an issue again


        solution = get_string_input(f"  Enter the solution for '{issue}': ")
        issues_list.append({'issue': issue, 'solution': solution})

        add_another = get_string_input("  Add another issue for this product? (y/n): ").lower()
        if add_another != 'y':
            break
    return issues_list

def collect_weekly_metrics() -> dict:
    """
    Collects weekly operational metrics for each product defined in `PRODUCTS`.
    For each product, it prompts for ticket tracking data (total created,
    total resolved, major issues) and maintenance task data (patch level,
    clusters targeted, clusters patched).

    The collected data is structured in a dictionary format.

    Returns:
        A dictionary containing the collected weekly metrics, structured as:
        {
            'products': {
                product_name: {
                    'ticket_tracking': {
                        'total_created': int,
                        'total_resolved': int,
                        'major_issues': list[dict[str, str]]
                    },
                    'maintenance_tasks': {
                        'patch_level_completed': str,
                        'clusters_targeted': int,
                        'clusters_successfully_patched': int
                    }
                },
                # ... more products
            }
        }
    """
    weekly_data = {'products': {}} # Initialize the main data structure

    print("Starting weekly metrics collection...\n")

    for product_name in PRODUCTS:
        print(f"--- Collecting data for {product_name} ---")

        # Initialize structure for the current product
        weekly_data['products'][product_name] = {
            'ticket_tracking': {},
            'maintenance_tasks': {}
        }

        # Ticket Tracking section
        print("\n-- Ticket Tracking --")
        total_created = get_integer_input(f"  Enter total tickets created for {product_name}: ")
        total_resolved = get_integer_input(f"  Enter total tickets resolved for {product_name}: ")
        print("  -- Major Issues & Solutions --")
        major_issues = get_major_issues() # Collect major issues for this product

        weekly_data['products'][product_name]['ticket_tracking'] = {
            'total_created': total_created,
            'total_resolved': total_resolved,
            'major_issues': major_issues
        }

        # Maintenance Tasks section
        print("\n-- Maintenance Tasks --")
        patch_level_completed = get_string_input(f"  Enter patch level completed for {product_name}: ")
        clusters_targeted = get_integer_input(f"  Enter number of clusters targeted for {product_name}: ")
        clusters_successfully_patched = get_integer_input(f"  Enter number of clusters successfully patched for {product_name}: ")

        weekly_data['products'][product_name]['maintenance_tasks'] = {
            'patch_level_completed': patch_level_completed,
            'clusters_targeted': clusters_targeted,
            'clusters_successfully_patched': clusters_successfully_patched
        }
        print(f"--- Data collection for {product_name} complete ---\n")

    print("All weekly metrics collected.")
    return weekly_data

# --- File Operations Functions ---

def get_current_week_details() -> tuple[str, str]:
    """
    Generates a filename suffix for the current week's metrics and the week's start date.
    The filename suffix is in the format 'metrics_YYYY-WW.json'.
    The week start date is the date of the Monday of the current week (format: YYYY-MM-DD).

    Returns:
        A tuple containing:
            - filename_suffix (str): e.g., 'metrics_2023-42.json'
            - week_start_date_str (str): e.g., '2023-10-16'
    """
    today = datetime.date.today()
    # .isocalendar() returns (ISO year, ISO week number, ISO weekday)
    year, week_num, _ = today.isocalendar()

    # Calculate Monday of the current week
    # today.weekday() is 0 for Monday, 6 for Sunday
    monday_of_week = today - datetime.timedelta(days=today.weekday())

    filename_suffix = f"metrics_{year:04d}-{week_num:02d}.json"
    week_start_date_str = monday_of_week.strftime("%Y-%m-%d")

    return filename_suffix, week_start_date_str

def save_metrics_to_file(data_to_save: dict, directory: str, filename: str) -> None:
    """
    Saves the given data dictionary to a JSON file in the specified directory and filename.
    The JSON data is pretty-printed with an indent of 4 spaces.
    It creates the directory if it doesn't exist.

    Args:
        data_to_save: The dictionary containing the metrics to save.
        directory: The directory path where the file should be saved.
        filename: The name of the file (e.g., 'metrics_2023-42.json').
    """
    # Ensure the data directory exists
    if not os.path.exists(directory):
        try:
            os.makedirs(directory)
            print(f"Info: Created data directory: {directory}")
        except OSError as e:
            print(f"Error: Could not create data directory {directory}: {e}")
            return # Stop if directory creation fails

    filepath = os.path.join(directory, filename)

    try:
        with open(filepath, 'w') as file_handle:
            json.dump(data_to_save, file_handle, indent=4)
        print(f"Success: Metrics successfully saved to {filepath}")
    except IOError as e:
        print(f"Error: Could not save metrics to {filepath}. IOError: {e}")
    except Exception as e: # Catch any other unexpected errors during save
        print(f"Error: An unexpected error occurred while saving to {filepath}: {e}")

def list_available_metric_files(directory: str) -> list[str]:
    """
    Lists all '.json' files in the specified directory.
    Useful for finding previously saved metric files.

    Args:
        directory: The path to the directory to scan (e.g., DATA_DIR).

    Returns:
        A sorted list of '.json' filenames. Returns an empty list if no
        such files are found or if the directory doesn't exist.
    """
    if not os.path.exists(directory) or not os.path.isdir(directory):
        print(f"Info: Data directory '{directory}' not found. No files to list.")
        return []

    # List comprehension to find all files ending with .json
    files = [f for f in os.listdir(directory) if f.endswith('.json') and os.path.isfile(os.path.join(directory, f))]
    files.sort() # Sort files, e.g., chronologically if names are structured by date

    if not files:
        print(f"Info: No metric files (.json) found in '{directory}'.")
    return files

def load_metrics_from_file(filepath: str) -> dict | None:
    """
    Loads metrics data from a specified JSON file.

    Args:
        filepath: The full path to the metrics file to load.

    Returns:
        A dictionary containing the loaded metrics data if successful,
        or None if an error occurs (e.g., file not found, invalid JSON).
    """
    try:
        with open(filepath, 'r') as file_handle:
            data = json.load(file_handle)
        return data
    except FileNotFoundError:
        print(f"Error: File not found at '{filepath}'.")
        return None
    except json.JSONDecodeError:
        print(f"Error: Could not decode JSON from '{filepath}'. The file might be corrupted or not valid JSON.")
        return None
    except Exception as e: # Catch any other unexpected errors during load
        print(f"Error: An unexpected error occurred while loading '{filepath}': {e}")
        return None

# --- Display Functions ---

def display_metrics(metrics_data: dict) -> None:
    """
    Displays the loaded metrics data in a clear, readable JSON format.

    Args:
        metrics_data: A dictionary containing the metrics data.
                      Expected to include 'week_start_date' and 'products' keys.
    """
    if not metrics_data:
        print("Info: No metrics data provided to display.")
        return

    print("\n--- Displaying Stored Metrics ---")
    # Using json.dumps for a consistent and pretty-printed format
    print(json.dumps(metrics_data, indent=4))
    print("--- End of Metrics ---")

# --- Main Application Logic & Menu Handlers ---

def handle_new_metrics_entry() -> None:
    """
    Coordinates the process of collecting new weekly metrics and saving them to a file.
    It retrieves the current week's details for filename and data enrichment.
    """
    print("\n--- Enter New Weekly Metrics ---")
    collected_data = collect_weekly_metrics()

    filename_suffix, week_start_date = get_current_week_details()

    # Add week_start_date to the collected data for context within the file
    collected_data['week_start_date'] = week_start_date

    save_metrics_to_file(collected_data, DATA_DIR, filename_suffix)

def handle_view_past_metrics() -> None:
    """
    Coordinates the process of listing available metric files, allowing user
    selection, loading the selected file's data, and displaying it.
    """
    print("\n--- View Past Metrics ---")
    available_files = list_available_metric_files(DATA_DIR)

    if not available_files:
        # Message already printed by list_available_metric_files if directory is empty or missing
        return

    print("\nAvailable metric files:")
    for i, filename in enumerate(available_files):
        print(f"  {i + 1}. {filename}")

    while True:
        try:
            # Prompt user to select a file by number
            choice_num = get_integer_input(f"Select a file number to view (1-{len(available_files)}), or 0 to cancel: ")
            if choice_num == 0:
                print("Cancelled viewing past metrics.")
                return
            if 1 <= choice_num <= len(available_files):
                selected_filename = available_files[choice_num - 1]
                filepath = os.path.join(DATA_DIR, selected_filename)
                metrics_data = load_metrics_from_file(filepath)
                if metrics_data: # If loading was successful
                    display_metrics(metrics_data)
                break # Exit selection loop
            else:
                print(f"Invalid selection. Please enter a number between 1 and {len(available_files)}, or 0 to cancel.")
        except ValueError: # Should be caught by get_integer_input, but as a defensive measure
            print("Invalid input. Please enter a number.")


def main_menu() -> None:
    """
    Displays the main interactive menu for the Cloud Metrics Tracker.
    Handles user navigation to different functionalities like entering new data,
    viewing past data, or exiting the application.
    """
    # Ensure data directory exists at startup.
    # This is a good place as it's central to the application's operation.
    if not os.path.exists(DATA_DIR):
        try:
            os.makedirs(DATA_DIR)
            print(f"Info: Data directory '{DATA_DIR}' created for storing metrics.")
        except OSError as e:
            # This is not critical for menu to show, but inform user.
            # File operations might fail if directory cannot be created.
            print(f"Warning: Could not create data directory '{DATA_DIR}': {e}. File operations may fail.")

    while True:
        print("\n--- Cloud Metrics Tracker Menu ---")
        print("1. Enter New Weekly Metrics")
        print("2. View Past Metrics")
        print("3. Exit")

        choice = get_string_input("Enter your choice (1-3): ")

        if choice == '1':
            handle_new_metrics_entry()
        elif choice == '2':
            handle_view_past_metrics()
        elif choice == '3':
            print("Exiting Cloud Metrics Tracker. Goodbye!")
            break
        else:
            print("Invalid choice. Please enter a number between 1 and 3.")

if __name__ == "__main__":
    # The main_menu() function now handles data directory creation.
    # This keeps the __main__ block clean and focused on starting the application.
    main_menu()
