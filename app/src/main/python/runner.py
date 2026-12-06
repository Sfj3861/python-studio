"""Python Studio runtime entry points for embedded CPython on Android."""
import contextlib
import io
import sys
import traceback


def _format_locals(frame):
    values = []
    for name, value in frame.f_locals.items():
        if name.startswith("__"):
            continue
        try:
            rendered = repr(value)
        except Exception:
            rendered = "<unavailable>"
        if len(rendered) > 240:
            rendered = rendered[:237] + "..."
        values.append(f"{name} = {rendered}")
    return "\n".join(values) if values else "(sin variables locales)"


def _capture(function):
    stdout, stderr = io.StringIO(), io.StringIO()
    try:
        with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr):
            function()
    except BaseException:
        traceback.print_exc(file=stderr)
    return stdout.getvalue() + stderr.getvalue()


def run_code(source):
    import builtins
    import _studio
    previous_input = builtins.input
    def studio_input(prompt=""):
        if prompt:
            print(prompt, end="", flush=True)
        return _studio.read_input(str(prompt))
    def execute():
        namespace = {"__name__": "__main__"}
        exec(compile(source, "<editor>", "exec"), namespace, namespace)
    try:
        builtins.input = studio_input
        return _capture(execute)
    finally:
        builtins.input = previous_input


def debug_code(source, breakpoints):
    import builtins
    import _studio
    previous_input = builtins.input
    breakpoint_lines = set(int(line) for line in breakpoints)
    step_requested = False
    def studio_input(prompt=""):
        if prompt:
            print(prompt, end="", flush=True)
        return _studio.read_input(str(prompt))
    def trace(frame, event, arg):
        nonlocal step_requested
        if event != "line" or frame.f_code.co_filename != "<editor>":
            return trace
        line = frame.f_lineno
        if line in breakpoint_lines or step_requested:
            reason = "Punto de interrupción" if line in breakpoint_lines else "Paso"
            command = _studio.debug_pause(line, _format_locals(frame), reason)
            if command == "stop":
                raise KeyboardInterrupt("Ejecución detenida desde el depurador.")
            step_requested = command == "step"
        return trace
    def execute():
        namespace = {"__name__": "__main__"}
        sys.settrace(trace)
        try:
            exec(compile(source, "<editor>", "exec"), namespace, namespace)
        finally:
            sys.settrace(None)
    try:
        builtins.input = studio_input
        return _capture(execute)
    finally:
        sys.settrace(None)
        builtins.input = previous_input


def pip_action(action, argument=""):
    import os
    try:
        import certifi
        os.environ.setdefault("SSL_CERT_FILE", certifi.where())
        os.environ.setdefault("REQUESTS_CA_BUNDLE", certifi.where())
    except ImportError:
        pass

    from pip._internal.cli.main import main
    commands = {
        "install": ["install", "--disable-pip-version-check", argument],
        "upgrade": ["install", "--upgrade", "--disable-pip-version-check", argument],
        "uninstall": ["uninstall", "--yes", argument],
        "list": ["list", "--disable-pip-version-check"],
        "freeze": ["freeze"],
        "check": ["check"],
        "versions": ["index", "versions", argument],
        "details": ["show", argument],
        "download": ["download", argument],
        "requirements": ["install", "--disable-pip-version-check", "-r", argument],
    }
    if action not in commands:
        return "Acción pip desconocida: " + action
    stdout, stderr = io.StringIO(), io.StringIO()
    try:
        with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr):
            code = main(commands[action])
    except BaseException:
        traceback.print_exc(file=stderr)
        code = 1
    output = stdout.getvalue() + stderr.getvalue()
    return output + ("\n[OK]" if code == 0 else f"\n[pip terminó con código {code}]")
