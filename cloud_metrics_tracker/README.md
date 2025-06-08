# Cloud Support Metrics Tracker

## Description

The Cloud Support Metrics Tracker is a Python script designed to help track weekly operational metrics for various cloud products. It provides a command-line interface (CLI) for data entry, storage, and viewing, making it easy to maintain a historical record of key support and maintenance activities.

## Features

-   **Manual Data Entry**: Allows users to input weekly metrics through a guided CLI process.
-   **Comprehensive Metrics**: Covers:
    -   **Ticket Tracking**: Total tickets created, total tickets resolved, and details of major issues (with solutions).
    -   **Maintenance Tasks**: Patch level completed, number of clusters targeted, and number of clusters successfully patched.
-   **JSON Data Storage**: Saves collected data in JSON format. Each week's metrics are stored in a separate file (e.g., `metrics_YYYY-WW.json`) within the `data/` directory.
-   **Data Viewing**: Enables users to list and view previously entered weekly metrics.
-   **CLI Menu**: Provides a simple menu for navigating between entering new data, viewing past data, and exiting the application.

## Products Tracked

The script is pre-configured to track metrics for the following products:

-   Nomad V2
-   Azure
-   Azure Shim
-   OpenShift
-   OpenShift on Shim

## File Structure

The project is organized as follows:

```
cloud_metrics_tracker/
├── data/
│   └── metrics_YYYY-WW.json  # Example: metrics_2023-42.json
├── tracker.py                # The main Python script
└── README.md                 # This file
```

-   `tracker.py`: The core script containing all logic for data collection, storage, and viewing.
-   `data/`: This directory stores all the weekly metric files in JSON format. A `.gitkeep` file might be present to ensure the directory is tracked by Git even when empty.

## Prerequisites

-   Python 3.x (no external libraries beyond the standard library are required)

## How to Run

1.  Ensure you have Python 3 installed on your system.
2.  Navigate to the `cloud_metrics_tracker` directory in your terminal:
    ```bash
    cd path/to/your/repository/cloud_metrics_tracker
    ```
3.  Run the script:
    ```bash
    python tracker.py
    ```
    or, if you have multiple Python versions:
    ```bash
    python3 tracker.py
    ```
4.  Follow the on-screen menu prompts to enter new metrics, view past metrics, or exit.

## Data Format

Each JSON file stored in the `data/` directory represents the metrics for a single week. The structure of the JSON data is as follows:

```json
{
    "week_start_date": "YYYY-MM-DD", // Monday of the week data was collected for
    "products": {
        "Nomad V2": { // Product Name
            "ticket_tracking": {
                "total_created": 0,
                "total_resolved": 0,
                "major_issues": [
                    {
                        "issue": "Example issue description",
                        "solution": "Example solution description"
                    }
                ]
            },
            "maintenance_tasks": {
                "patch_level_completed": "Patch Level X.Y.Z",
                "clusters_targeted": 0,
                "clusters_successfully_patched": 0
            }
        },
        // ... data for other products ...
    }
}
```
-   `week_start_date`: The date of the Monday for the week the metrics pertain to.
-   `products`: A dictionary where each key is a product name.
    -   Each product contains `ticket_tracking` and `maintenance_tasks` objects with their respective metrics.

## Future Enhancements (Optional)

The script is designed with modularity in mind, allowing for potential future enhancements such as:

-   Adding new products or metrics with relative ease.
-   Integration with APIs for automated retrieval of certain metrics (e.g., ticket data from a helpdesk system).
-   Basic data analysis or report generation features.
-   A web interface or GUI for more user-friendly interaction.

This provides a foundation for a more comprehensive metrics tracking system.
```
