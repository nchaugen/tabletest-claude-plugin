```python
# Before — two whole prescriptions per case, and only the id says what the nurse did.
@pytest.mark.parametrize(("ward", "on_file", "on_screen", "sign_offs"), [
    pytest.param("general ward", order(grams=1), order(grams=2), {"second nurse"}, id="dose raised on the ward"),
    pytest.param("intensive care", order(grams=1), order(grams=2), {"second nurse", "pharmacist"}, id="dose raised in intensive care"),
    pytest.param("general ward", order(grams=1), None, {"second nurse"}, id="drug stopped"),
])

# After — the situation and the action are the columns.
# Fixture: the standing order is paracetamol 1 g, four times a day.
@pytest.mark.parametrize(("ward", "change", "sign_offs"), [
    pytest.param("general ward",   "no change",       set(),                        id="unchanged on a general ward"),
    pytest.param("intensive care", "no change",       set(),                        id="unchanged in intensive care"),
    pytest.param("general ward",   "raises the dose", {"second nurse"},               id="dose raised on a general ward"),
    pytest.param("intensive care", "raises the dose", {"second nurse", "pharmacist"}, id="dose raised in intensive care"),
    pytest.param("general ward",   "stops the drug",  {"second nurse"},               id="drug stopped"),
])
def test_sign_offs_a_change_needs(ward, change, sign_offs):
    review = chart_review(STANDING_ORDER, CHANGES[change](STANDING_ORDER), ward)
    assert review.sign_offs == sign_offs
```

`CHANGES` maps each word to the change it names, so the test body has no branch.
