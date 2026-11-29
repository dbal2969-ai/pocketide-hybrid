# Third-party code in the Python benchmark tasks

The folders under `tasks/` and `solutions/` hold code that is not PocketIDE's. `make_python.py` builds them from the upstream
repositories; the same tasks are packed as zip files in `app/src/main/assets/bench/reliable/python/`.

| Tasks | Project | Licence | Copyright |
| --- | --- | --- | --- |
| `rich_*` | [Textualize/rich](https://github.com/Textualize/rich) | MIT: `third_party/rich/LICENSE.txt` | Copyright (c) 2020 Will McGugan |
| `requests_*` | [psf/requests](https://github.com/psf/requests) | Apache-2.0: `third_party/requests/LICENSE.txt`, `NOTICE.txt` | Copyright 2019 Kenneth Reitz |

What each task holds, and how it differs from upstream:

- `tasks/<id>/`: the package's source **as it was at the commit just before the upstream fix** (so it still has the bug), and
  only the package and the test files the check needs; everything else in the upstream repository is left out. The test file has
  the upstream fix's own test changes applied, and a small `conftest.py` written for the benchmark is added.
- `solutions/<id>/`: the one file the upstream fix changed, as it is after that fix.
- No other change is made to the upstream files. The task ids are the upstream pull-request numbers.

The task list (which fixes, and each problem statement) follows the public task list of Kaggle's Gemma 4 Developer Agent
Competition; the statements are the upstream issue and pull-request texts.
