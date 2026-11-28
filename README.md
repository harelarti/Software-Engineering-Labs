# Software Engineering - Lab 5

MySQL: a small inventory and purchasing database (products, suppliers, customers,
orders) and the 17 homework queries. [REPORT.md](REPORT.md) (Hebrew) has the
schema, every query with its result, and the tester output.

| File | What it does |
|------|--------------|
| `init.sql` | Creates the four tables with primary and foreign keys and inserts the data |
| `q01_solution.sql` … `q17_solution.sql` | One query per question |

## Run

Each file runs as is in MySQL Workbench: run `init.sql` on an empty schema,
then any `qXX_solution.sql`.

To check the submission, zip the 18 `.sql` files flat (no folder inside) as
`329096721_331823377.zip`:

```sh
zip -j 329096721_331823377.zip init.sql q*_solution.sql
```

Then open `MySQLTester.jar`, connect to the server (the tester creates the
schema itself) and drop the zip on the window. All 21 checks pass.
