
import os

log_file = "test_run_final.log"

if os.path.exists(log_file):
    try:
        with open(log_file, "r", encoding="utf-16") as f:
            print(f.read())
    except:
        try:
            with open(log_file, "r", encoding="utf-8") as f:
                print(f.read())
        except:
             try:
                with open(log_file, "r", encoding="mbcs") as f:
                    print(f.read())
             except Exception as e:
                print(f"Error reading file: {e}")
else:
    print("Log file not found")
