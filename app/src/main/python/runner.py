"""Execution bridge used by the Android editor."""

import contextlib
import io
import traceback


def run_code(source: str) -> str:
    """Execute source code and return stdout/stderr or a traceback."""
    stdout = io.StringIO()
    stderr = io.StringIO()
    namespace = {"__name__": "__main__"}

    try:
        compiled = compile(source, "<editor>", "exec")
        with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr):
            exec(compiled, namespace, namespace)
    except BaseException:
        traceback.print_exc(file=stderr)

    result = stdout.getvalue()
    error_output = stderr.getvalue()
    if error_output:
        result += error_output
    return result
