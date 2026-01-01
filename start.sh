#!/bin/bash

echo "iG26 Personal Account Web Application"
echo "====================================="

echo "Starting the application..."
echo ""

# Start backend in background
echo "Starting backend server..."
cd /workspace/backend
pip install -r requirements.txt > /dev/null 2>&1
python main.py > backend.log 2>&1 &
BACKEND_PID=$!
echo "Backend server started with PID $BACKEND_PID"

# Wait a moment for backend to start
sleep 3

# Start frontend in background
echo "Starting frontend server..."
cd /workspace/frontend
npm install > /dev/null 2>&1
npm run dev > frontend.log 2>&1 &
FRONTEND_PID=$!

echo "Frontend server started with PID $FRONTEND_PID"
echo ""
echo "Application is now running!"
echo "Backend: http://localhost:8000"
echo "Frontend: http://localhost:3000"
echo ""
echo "To stop the application, run: pkill -P $$"

# Wait for processes
wait $BACKEND_PID $FRONTEND_PID