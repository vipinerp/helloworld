from flask import Flask, render_template, jsonify

app = Flask(__name__)

# Sample data - in a real app, this would come from a database
achievements = [
    {"id": 1, "title": "Successful Nomad Cluster Migration", "description": "Migrated all production services from the old cluster to the new one with zero downtime.", "date": "2023-10-15"},
    {"id": 2, "title": "Reduced P99 Latency by 50%", "description": "Optimized Kubernetes ingress routing and pod scaling, resulting in a significant performance improvement.", "date": "2023-09-01"},
    {"id": 3, "title": "Automated Patching Process", "description": "Created an Ansible playbook to automate monthly OS patching for over 200 servers.", "date": "2023-08-20"},
]

projects = [
    {"id": 1, "name": "AKS Upgrade to 1.26", "status": "In Progress", "owner": "SME Team A", "due_date": "2023-12-01", "details": "Upgrading all AKS clusters to version 1.26. Currently in staging environment."},
    {"id": 2, "name": "New Cluster Build for App 'Phoenix'", "status": "Completed", "owner": "SME Team B", "due_date": "2023-11-10", "details": "Built a new, isolated Kubernetes cluster for the high-security 'Phoenix' application."},
    {"id": 3, "name": "Vulnerability Remediation Q4", "status": "On Track", "owner": "Security Team", "due_date": "2023-12-31", "details": "Addressing all critical and high vulnerabilities identified in the latest scan."},
    {"id": 4, "name": "Nomad to Kubernetes Migration Planning", "status": "Planning", "owner": "Architecture Team", "due_date": "2024-03-01", "details": "Developing the migration strategy for moving the remaining Nomad workloads to Kubernetes."},
]

tickets = [
    {"id": 8934, "summary": "Pod CrashLoopBackOff on 'auth-service'", "status": "Open", "priority": "High", "assignee": "SME-1"},
    {"id": 8933, "summary": "Failed to provision new AKS cluster", "status": "In Progress", "priority": "High", "assignee": "SME-2"},
    {"id": 8930, "summary": "User access request for 'data-prod' namespace", "status": "Resolved", "priority": "Medium", "assignee": "SME-4"},
    {"id": 8925, "summary": "Spike in 5xx errors from ingress controller", "status": "Resolved", "priority": "Critical", "assignee": "SME-1"},
    {"id": 8921, "summary": "Enlarge disk size for Prometheus server", "status": "In Progress", "priority": "Low", "assignee": "SME-3"},
]

@app.route('/')
def index():
    return render_template('index.html')

@app.route('/api/achievements', methods=['GET'])
def get_achievements():
    return jsonify(achievements)

@app.route('/api/projects', methods=['GET'])
def get_projects():
    return jsonify(projects)

@app.route('/api/tickets', methods=['GET'])
def get_tickets():
    return jsonify(tickets)

if __name__ == '__main__':
    app.run(debug=True)
