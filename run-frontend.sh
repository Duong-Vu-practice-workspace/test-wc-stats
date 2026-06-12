#!/bin/bash
# Start the Streamlit frontend
cd "$(dirname "$0")/frontend"
source venv/bin/activate

echo "Starting WC Stats Frontend on port 8501..."
streamlit run app.py --server.port 8501 --server.headless true
