from pathlib import Path
import pytest
import claims_dates as c

cases = (Path(__file__).parents[2]/"docs/cases.tsv").read_text(encoding="utf8").splitlines()

@pytest.mark.parametrize("row",cases)
def test_claim(row):
    event,text,expected=row.split("\t")
    if text.startswith("@"):
        request=c.build_request(c.missing_documents(event,text[1:].split(",")))
        assert (expected in request if expected!="OK" else not request)
        return
    r=c.process_texts({"file":text.split("~")},event)
    if expected[0].isdigit():
        assert not r["ПРОВЕРИТЬ"] and expected in r.values()
    else:
        assert r["ПРОВЕРИТЬ"] and expected in str(r["ПРИЧИНЫ"])
        if expected=="разрыв":
            assert r["ПЕРИОД_ПО"]=="10.03.2025"
