import subprocess
import sys
import os
import argparse

def run_gradle_task(task):
    print(f"Running Gradle task: {task}...")
    # Use gradlew from the root directory
    gradlew = "./gradlew" if os.name != 'nt' else "gradlew.bat"

    # Check if we are in the root directory, if not, try to find it
    if not os.path.exists(gradlew):
        gradlew = os.path.join("..", gradlew)

    try:
        result = subprocess.run([gradlew, task], capture_output=True, text=True)
        if result.returncode == 0:
            print(f"SUCCESS: {task}")
            return True
        else:
            print(f"FAILURE: {task}")
            print(result.stdout)
            print(result.stderr)
            return False
    except Exception as e:
        print(f"Error executing {task}: {e}")
        return False

def main():
    parser = argparse.ArgumentParser(description="OxyBeat Pre-Deployment Check")
    parser.add_argument("--skip-ui", action="store_true", help="Skip UI automated tests (connectedAndroidTest)")
    args = parser.parse_args()

    print("--- OxyBeat Pre-Deployment Check ---")

    tasks = [
        ":app:detekt",
        ":app:testDebugUnitTest",
        ":wear:testDebugUnitTest"
    ]

    if not args.skip_ui:
        tasks.append(":app:connectedDebugAndroidTest")
        tasks.append(":wear:connectedDebugAndroidTest")

    all_passed = True
    for task in tasks:
        if not run_gradle_task(task):
            all_passed = False
            break

    if all_passed:
        mode = "Unit and UI" if not args.skip_ui else "Unit"
        print(f"\n[READY] All {mode} tests passed! Proceeding to deployment...")
        sys.exit(0)
    else:
        print("\n[BLOCKED] Tests failed. Please fix issues before deploying.")
        sys.exit(1)

if __name__ == "__main__":
    main()
