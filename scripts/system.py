"""Run only on disposable test databases. Standard Python 3, no dependencies."""
from concurrent.futures import ThreadPoolExecutor
from decimal import Decimal
import json
from urllib.request import build_opener, ProxyHandler, Request
from urllib.error import HTTPError
from uuid import uuid4

bank = 'http://127.0.0.1:8080/casino/bank/api'
game = 'http://127.0.0.1:8081/casino/slots/api'


def call(base, path, method='GET', body=None, expected=200, key=None):
    headers = {'Content-Type': 'application/json'}
    if key:
        headers['Idempotency-Key'] = str(key)
    req = Request(base + path, json.dumps(body).encode() if body is not None else None,
                  headers, method=method)
    try:
        response = build_opener(ProxyHandler({})).open(req, timeout=30)
    except HTTPError as err:
        response = err
    with response:
        raw = response.read()
        assert response.code in ([expected] if isinstance(expected, int) else expected), (
            method, path, response.code, raw[:400])
        if response.code >= 400:
            return response.code
        return json.loads(raw, parse_float=Decimal) if 'html' not in path else raw


def b(*args, **kwargs):
    return call(bank, *args, **kwargs)


def g(*args, **kwargs):
    return call(game, *args, **kwargs)


def main():
    for root, count in [(bank, 13), (game, 9)]:
        host = root.split('/casino')[0]
        assert b'swagger-ui' in call(host, '/swagger-ui/index.html')
        spec = call(host, '/v3/api-docs')
        assert sum(len(v) for v in spec['paths'].values()) == count
        print('Swagger OK', count)
    name = {'firstName': 'Ada', 'lastName': 'Test'}
    b('/user', 'POST', {}, 400)
    uid = b('/user', 'POST', name, 201)['userId']
    user = f'/user/{uid}'
    assert b(user) == dict(name, userId=uid)
    assert b(user) in b('/users')
    b(user, 'PUT', {}, 400)
    name['firstName'] = 'Mira'
    assert b(user, 'PUT', name)['firstName'] == 'Mira'

    def balance():
        return b(user + '/balance')['currentBalance']

    assert balance() == 0
    tx = '/transaction' + user
    deposit = {'amount': 100, 'invoicingParty': 'bank'}
    b(tx, 'POST', dict(deposit, amount=-1), 400)
    b(tx, 'POST', dict(deposit, amount=0.001), 400)
    item = b(tx, 'POST', deposit, 201)
    path = '/transaction/' + str(item['transactionId'])
    assert b(path) == item
    for url in ['/transactions', '/transactions/party/bank', '/transactions' + user]:
        assert item in b(url)
    change = dict(deposit, userId=uid, amount=110)
    b(path, 'PUT', dict(change, amount=0), 400)
    b(path, 'PUT', change)
    assert balance() == 110
    assert b(path, 'DELETE') == change and balance() == 0
    for method in ['GET', 'DELETE', 'PUT']:
        b(path, method, change if method == 'PUT' else None, 404)
    b(tx, 'POST', deposit, 201)
    assert g('/info/rules')['win']
    assert g('/info/chances')['houseEdge'] == Decimal('0.005')
    assert g('/stats' + user)['rounds'] == 0
    initial = g('/stats')
    bet = {'userId': uid, 'stake': 10}
    for invalid in [0, -1, 101, 1.1, None]:
        g('/play', 'POST', dict(bet, stake=invalid), 400)
    key = uuid4()
    with ThreadPoolExecutor(4) as pool:
        repeated = list(pool.map(lambda _: g('/play', 'POST', bet, key=key), range(4)))
    win = repeated[0]
    assert all(x == win for x in repeated)
    assert len(g('/games' + user)) == 1
    result = '/game/' + str(win['gameId'])
    assert g(result) == win and win in g('/games')
    assert balance() == 100 + win['netProfit']
    assert g('/stats' + user)['netProfit'] == win['netProfit']
    assert g('/stats')['netProfit'] == initial['netProfit'] + win['netProfit']
    assert g(result, 'DELETE') == win
    for method in ['GET', 'DELETE']:
        g(result, method, expected=404)
    assert g('/stats') == initial and balance() == 100 + win['netProfit']
    assert b(user, 'DELETE') == name
    for url in [user, user + '/balance', '/transactions' + user]:
        b(url, expected=404)
    b(user, 'DELETE', expected=404)
    b(user, 'PUT', name, 404)
    b(tx, 'POST', deposit, 404)
    g('/play', 'POST', bet, 404)
    g('/stats' + user, expected=404)
    assert g('/games' + user) == []
    second = b('/user', 'POST', name, 201)['userId']
    url = f'/transaction/user/{second}'
    b(url, 'POST', deposit, 201)
    with ThreadPoolExecutor(6) as pool:
        results = list(pool.map(lambda _: b(url, 'POST', dict(deposit, amount=-80),
                                             [201, 400]), range(6)))
    assert results.count(400) == 5
    assert b(f'/user/{second}/balance')['currentBalance'] == 20
    # Verify both result paths whenever observed. Exact stops are tested in RoundTest.
    second_user = f'/user/{second}'
    b(url, 'POST', deposit, 201)
    outcomes = set()
    for _ in range(32):
        before = b(second_user + '/balance')['currentBalance']
        row = g('/play', 'POST', {'userId': second, 'stake': 1})
        won = row['reels'].count('1') >= 2
        expected = Decimal('1.99') if won else 0
        assert row['payout'] == expected and row['netProfit'] == expected - 1
        assert b(second_user + '/balance')['currentBalance'] == before + expected - 1
        outcomes.add(row['result'])
    print('32 balances checked, observed', sorted(outcomes))
    slot_rows = b('/transactions/party/slots')
    protected = next(x for x in slot_rows if x['userId'] == second)
    b('/transaction/' + str(protected['transactionId']), 'DELETE', expected=400)
    assert g('/stats' + second_user)['rounds'] == 32
    print('22 operations OK, 4 concurrent replays, 6 competing debits OK')


if __name__ == '__main__':
    main()
