#!/usr/bin/env python3
"""ShnoodI Android dev toolbox — python dev.py"""

import subprocess, sys, os, io, glob

# ── UTF-8 stdout on Windows ───────────────────────────────────────────────────
if sys.platform == "win32":
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

PROJECT_ROOT = os.path.dirname(os.path.abspath(__file__))
GRADLEW      = "./gradlew"
APK_DEBUG    = "app/build/outputs/apk/debug/app-debug.apk"
PACKAGE      = "com.shnoodi.game"
ACTIVITY     = f"{PACKAGE}/.presentation.game.ShnoodIGLES10Activity"

# ── Git Bash auto-detection ───────────────────────────────────────────────────
def _find_git_bash() -> str | None:
    pf  = os.environ.get("ProgramFiles",  r"C:\Program Files")
    pf86= os.environ.get("ProgramFiles(x86)", r"C:\Program Files (x86)")
    candidates = [
        os.path.join(pf,   "Git", "bin", "bash.exe"),
        os.path.join(pf86, "Git", "bin", "bash.exe"),
        r"C:\Git\bin\bash.exe",
    ]
    for path in candidates:
        if os.path.isfile(path):
            return path
    return None

GIT_BASH = _find_git_bash()

# ── Java auto-detection ───────────────────────────────────────────────────────
def _win_to_unix_path(path: str) -> str:
    """Convert C:\\foo\\bar to /c/foo/bar for MINGW64/Git Bash."""
    p = path.replace("\\", "/")
    if len(p) >= 2 and p[1] == ":":
        p = "/" + p[0].lower() + p[2:]
    return p


def _find_java_home() -> str | None:
    if jh := os.environ.get("JAVA_HOME"):
        if os.path.isfile(os.path.join(jh, "bin", "java.exe")):
            return jh
    # Ordered list of Windows candidate roots
    pf  = os.environ.get("ProgramFiles",  r"C:\Program Files")
    pf86= os.environ.get("ProgramFiles(x86)", r"C:\Program Files (x86)")
    candidates = [
        # Eclipse Adoptium / Temurin
        *glob.glob(os.path.join(pf, "Eclipse Adoptium", "jdk-*")),
        # Microsoft OpenJDK
        *glob.glob(os.path.join(pf, "Microsoft", "jdk-*")),
        # Amazon Corretto
        *glob.glob(os.path.join(pf, "Amazon Corretto", "jdk*")),
        # Android Studio bundled JBR
        os.path.join(pf, "Android", "Android Studio", "jbr"),
        os.path.join(pf, "Android", "Android Studio", "jre"),
        # Oracle JDK
        *glob.glob(os.path.join(pf, "Java", "jdk-*")),
        *glob.glob(os.path.join(pf, "Java", "jdk*")),
        # 32-bit fallback
        *glob.glob(os.path.join(pf86, "Java", "jdk*")),
    ]
    for path in candidates:
        if os.path.isfile(os.path.join(path, "bin", "java.exe")):
            return path
    return None

JAVA_HOME = _find_java_home()

# ── colours ───────────────────────────────────────────────────────────────────
CYAN   = "\033[1;36m"
YELL   = "\033[33m"
GREEN  = "\033[1;32m"
GREY   = "\033[90m"
RED    = "\033[31m"
BOLD   = "\033[1m"
RST    = "\033[0m"

# ── command runner ────────────────────────────────────────────────────────────
def run(cmd: str) -> None:
    os.chdir(PROJECT_ROOT)
    shell = [GIT_BASH, "-c"] if GIT_BASH else ["bash", "-c"]
    if JAVA_HOME:
        jh = _win_to_unix_path(JAVA_HOME)
        preamble = f'export JAVA_HOME="{jh}" && export PATH="$JAVA_HOME/bin:$PATH" && '
        full_cmd = preamble + cmd
    else:
        full_cmd = cmd
    print(f"\n{GREY}$ {cmd}{RST}")
    print("─" * 72)
    try:
        subprocess.run(shell + [full_cmd])
    except KeyboardInterrupt:
        pass
    print()

# ── menu tree (label, command_or_submenu) ─────────────────────────────────────
# command = str   →  run it
# submenu = list  →  recurse
MENU = [
    ("Build", [
        ("assembleDebug",         f"{GRADLEW} assembleDebug 2>&1 | tail -60"),
        ("clean + assembleDebug", f"{GRADLEW} clean assembleDebug 2>&1 | tail -60"),
        ("assembleRelease",       f"{GRADLEW} assembleRelease 2>&1 | tail -60"),
        ("clean",                 f"{GRADLEW} clean 2>&1"),
        ("lint",                  f"{GRADLEW} lintDebug 2>&1 | tail -40"),
        ("build (full output)",   f"{GRADLEW} assembleDebug 2>&1"),
    ]),
    ("Test", [
        ("all unit tests",                f"{GRADLEW} testDebugUnitTest 2>&1 | tail -40"),
        ("all unit tests (full output)",  f"{GRADLEW} testDebugUnitTest 2>&1"),
        ("BallTest",                      f"{GRADLEW} testDebugUnitTest --tests com.shnoodi.game.BallTest 2>&1"),
        ("StrategyTest",                  f"{GRADLEW} testDebugUnitTest --tests com.shnoodi.game.logic.StrategyTest 2>&1"),
        ("PhysicsEngineTest",             f"{GRADLEW} testDebugUnitTest --tests com.shnoodi.game.logic.PhysicsEngineTest 2>&1"),
        ("EventBusTest",                  f"{GRADLEW} testDebugUnitTest --tests com.shnoodi.game.EventBusTest 2>&1"),
    ]),
    ("ADB & Device", [
        ("devices",                "adb devices 2>&1"),
        ("install debug APK",      f"adb install -r {APK_DEBUG} 2>&1"),
        ("install (keep data)",    f"adb install -r -d {APK_DEBUG} 2>&1"),
        ("uninstall",              f"adb uninstall {PACKAGE} 2>&1"),
        ("launch app",             f"adb shell am start -n {ACTIVITY} 2>&1"),
        ("force stop",             f"adb shell am force-stop {PACKAGE} 2>&1"),
        ("clear app data",         f"adb shell pm clear {PACKAGE} 2>&1"),
        ("app version on device",  f"adb shell dumpsys package {PACKAGE} | grep versionName"),
        ("screenshot → desktop",   "adb exec-out screencap -p > ~/Desktop/screen.png && echo saved"),
    ]),
    ("Logcat", [
        ("app filter (shnoodi/GLES)",  "adb logcat | grep -iE 'shnoodi|ShnoodI|GLES'"),
        ("GL surface view",            "adb logcat -s GLSurfaceView:V"),
        ("crashes only",               "adb logcat -s AndroidRuntime:E System.err:W"),
        ("last 200 lines",             "adb logcat -t 200 2>&1"),
        ("clear buffer",               "adb logcat -c && echo cleared"),
    ]),
    ("Combos", [
        ("build → install",              f"{GRADLEW} assembleDebug 2>&1 | tail -20 && adb install -r {APK_DEBUG} 2>&1"),
        ("build → install → launch",     f"{GRADLEW} assembleDebug 2>&1 | tail -20 && adb install -r {APK_DEBUG} 2>&1 && adb shell am start -n {ACTIVITY}"),
        ("build → install → logcat",     f"{GRADLEW} assembleDebug 2>&1 | tail -20 && adb install -r {APK_DEBUG} 2>&1 && adb shell am start -n {ACTIVITY} 2>&1 && adb logcat | grep -iE 'shnoodi|ShnoodI|GLES'"),
        ("test + build",                 f"{GRADLEW} testDebugUnitTest assembleDebug 2>&1 | tail -30"),
        ("clean + test + build",         f"{GRADLEW} clean testDebugUnitTest assembleDebug 2>&1 | tail -40"),
    ]),
    ("Git", [
        ("status",            "git status"),
        ("log — last 10",     "git log --oneline -10"),
        ("log — graph",       "git log --oneline --graph --decorate -20"),
        ("diff (unstaged)",   "git diff"),
        ("diff (staged)",     "git diff --cached"),
        ("stash list",        "git stash list"),
    ]),
]

# ── rendering helpers ─────────────────────────────────────────────────────────
def _header(title: str = "") -> None:
    java_status = (f"{GREEN}Java: {JAVA_HOME}{RST}"
                   if JAVA_HOME else
                   f"{RED}JAVA_HOME not found — gradle will fail{RST}")
    bash_status = (f"{GREEN}bash: {GIT_BASH}{RST}"
                   if GIT_BASH else
                   f"{RED}Git Bash not found — commands may fail{RST}")
    print(f"\n{CYAN}  ShnoodI Dev Toolbox{RST}  {GREY}│{RST}  {java_status}  {GREY}│{RST}  {bash_status}\n")
    if title:
        print(f"  {BOLD}{title}{RST}\n")


def _print_items(items: list) -> None:
    for i, (label, _) in enumerate(items, 1):
        print(f"  {YELL}{i:2d}{RST}  {label}")
    print()
    print(f"  {YELL} 0{RST}  custom command")
    print(f"  {YELL} b{RST}  back / quit")
    print()


def _prompt(items: list) -> str:
    try:
        return input(f"{BOLD}Choice: {RST}").strip()
    except (KeyboardInterrupt, EOFError):
        return "b"


def _pause() -> None:
    try:
        input(f"{GREY}  Press Enter to continue…{RST}")
    except (KeyboardInterrupt, EOFError):
        pass
    print()

# ── navigation ────────────────────────────────────────────────────────────────
def show_submenu(title: str, items: list) -> None:
    while True:
        _header(title)
        _print_items(items)
        raw = _prompt(items)

        if raw.lower() in ("b", "q", "back", "quit", ""):
            return

        if raw == "0":
            try:
                cmd = input("Command: ").strip()
            except (KeyboardInterrupt, EOFError):
                continue
            if cmd:
                run(cmd)
                _pause()
            continue

        try:
            idx = int(raw) - 1
        except ValueError:
            print("  Invalid.\n")
            continue

        if 0 <= idx < len(items):
            label, value = items[idx]
            if isinstance(value, list):
                show_submenu(label, value)
            else:
                print(f"\n{GREEN}▶ {label}{RST}")
                run(value)
                _pause()
        else:
            print("  Out of range.\n")


def main_menu() -> None:
    while True:
        _header()
        for i, (label, _) in enumerate(MENU, 1):
            print(f"  {YELL}{i:2d}{RST}  {label}")
        print()
        print(f"  {YELL} 0{RST}  custom command")
        print(f"  {YELL} q{RST}  quit")
        print()

        raw = _prompt(MENU)

        if raw.lower() in ("q", "quit", "exit"):
            print("Bye.")
            return

        if raw == "0":
            try:
                cmd = input("Command: ").strip()
            except (KeyboardInterrupt, EOFError):
                continue
            if cmd:
                run(cmd)
                _pause()
            continue

        try:
            idx = int(raw) - 1
        except ValueError:
            print("  Invalid.\n")
            continue

        if 0 <= idx < len(MENU):
            label, value = MENU[idx]
            if isinstance(value, list):
                show_submenu(label, value)
            else:
                print(f"\n{GREEN}▶ {label}{RST}")
                run(value)
                _pause()
        else:
            print("  Out of range.\n")


if __name__ == "__main__":
    main_menu()
