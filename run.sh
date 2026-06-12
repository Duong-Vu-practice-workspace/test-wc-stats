#!/bin/bash
# Start both backend and frontend
cd "$(dirname "$0")"

echo "=== Starting WC Stats ==="
echo ""

# Start backend in background
echo "Starting backend..."
bash run-backend.sh &
BACKEND_PID=$!

# Wait for backend to start
echo "Waiting for backend to start..."
sleep 15

# Start frontend
echo "Starting frontend..."
bash run-frontend.sh &
FRONTEND_PID=$!

echo ""
echo "Backend: http://localhost:8080"
echo "Frontend: http://localhost:8501"
echo ""

# Wait for both
wait $BACKEND_PID $FRONTEND_PID
