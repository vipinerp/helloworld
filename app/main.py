from flask import Flask, render_template, jsonify, request

app = Flask(__name__)

shifts = []
next_shift_id = 1

@app.route('/')
def index():
    return render_template('index.html')

@app.route('/api/shifts', methods=['GET', 'POST'])
def handle_shifts():
    global next_shift_id
    if request.method == 'POST':
        data = request.get_json()
        if not data or 'employee_name' not in data or 'start_time' not in data or 'end_time' not in data:
            return jsonify({'error': 'Invalid input'}), 400
        new_shift = {
            'id': next_shift_id,
            'employee_name': data['employee_name'],
            'start_time': data['start_time'],
            'end_time': data['end_time']
        }
        shifts.append(new_shift)
        next_shift_id += 1
        return jsonify(new_shift), 201
    else: # GET
        return jsonify(shifts)

@app.route('/api/shifts/<int:shift_id>', methods=['PUT', 'DELETE'])
def handle_shift(shift_id):
    shift = next((s for s in shifts if s['id'] == shift_id), None)
    if not shift:
        return jsonify({'error': 'Shift not found'}), 404

    if request.method == 'PUT':
        data = request.get_json()
        if not data:
            return jsonify({'error': 'Invalid input'}), 400
        shift['employee_name'] = data.get('employee_name', shift['employee_name'])
        shift['start_time'] = data.get('start_time', shift['start_time'])
        shift['end_time'] = data.get('end_time', shift['end_time'])
        return jsonify(shift)
    elif request.method == 'DELETE':
        shifts.remove(shift)
        return jsonify({'message': 'Shift deleted successfully'})

if __name__ == '__main__':
    app.run(debug=True)
