# Smart Helmet Backend (Local)

## What this is
This is a tiny local server that receives crash alerts from the Android app.

## 1) Install Python
- Install **Python 3.10+** from python.org
- During install, enable **"Add Python to PATH"**

## 2) Install dependencies
Open PowerShell in this `backend` folder and run:

```powershell
python -m pip install -r requirements.txt
```

## 3) Run the backend

```powershell
python -m uvicorn server:app --host 0.0.0.0 --port 8080
```

You should see it running at:
- `http://127.0.0.1:8080/` (on your laptop)

## 4) Use it from your phone
Your phone must be on the **same Wi‑Fi** as your laptop.

1. Find your laptop’s IPv4 address:
   - Run `ipconfig` and copy the **IPv4 Address** (example: `192.168.1.5`)
2. In the Android app, set:
   - `BACKEND_URL` = `http://<YOUR_PC_IP>:8080/api/crash-alert`

Example:
`http://192.168.1.5:8080/api/crash-alert`

## 5) Test quickly
Open in browser:
- `http://127.0.0.1:8080/`
- `http://127.0.0.1:8080/docs` (Swagger UI)

