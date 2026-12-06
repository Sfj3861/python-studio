"""Python Studio execution and line-debugging bridge.

The Android app supplies Java bridge objects for interactive input and debugger
control. All user code is executed in a fresh namespace for each run.
"""

import builtins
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
            rendered = "<no se pudo mostrar>"
        if len(rendered) > 240:
            rendered = rendered[:237] + "..."
        values.append(f"{name} = {rendered}")
    return "\n".join(values) if values else "(sin variables locales)"


def _execute(source, input_provider=None, breakpoints=None, debugger=None):
    stdout = io.StringIO()
    stderr = io.StringIO()
    namespace = {"__name__": "__main__"}
    previous_input = builtins.input
    previous_trace = sys.gettrace()
    stop_requested = False
    step_requested = False
    breakpoint_lines = set(breakpoints or [])

    def studio_input(prompt=""):
        if prompt:
            stdout.write(str(prompt))
            stdout.flush()
        if input_provider is None:
            raise EOFError("No hay una consola interactiva conectada.")
        return input_provider.readLine(str(prompt))

    def trace(frame, event, arg):
        nonlocal stop_requested, step_requested
        if event != "line" or frame.f_code.co_filename != "<editor>":
            return trace

        line = frame.f_lineno
        should_pause = line in breakpoint_lines or step_requested
        if should_pause and debugger is not None:
            reason = "Punto de interrupción" if line in breakpoint_lines else "Paso"
            command = str(debugger.pause(line, _format_locals(frame), reason))
            if command == "stop":
                stop_requested = True
                raise KeyboardInterrupt("Ejecución detenida desde el depurador.")
            step_requested = command == "step"
        return trace

    try:
        builtins.input = studio_input
        compiled = compile(source, "<editor>", "exec")
        with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr):
            if debugger is not None:
                sys.settrace(trace)
            exec(compiled, namespace, namespace)
    except KeyboardInterrupt as exc:
        if str(exc):
            stderr.write(str(exc) + "\n")
        else:
            stderr.write("Ejecución interrumpida.\n")
    except BaseException:
        traceback.print_exc(file=stderr)
    finally:
        sys.settrace(previous_trace)
        builtins.input = previous_input

    output = stdout.getvalue()
    errors = stderr.getvalue()
    if errors:
        output += errors
    return output


def run_code(source, input_provider=None):
    """Run source and return combined stdout/stderr."""
    return _execute(source, input_provider=input_provider)


def debug_code(source, breakpoints, debugger, input_provider=None):
    """Run source with line breakpoints and continue/step/stop controls."""
    return _execute(
        source,
        input_provider=input_provider,
        breakpoints=breakpoints,
        debugger=debugger,
    )
