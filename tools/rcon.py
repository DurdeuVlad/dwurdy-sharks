import socket, struct, sys


def _recv_exact(s, n):
    data = b""
    while len(data) < n:
        chunk = s.recv(n - len(data))
        if not chunk:
            raise ConnectionError("RCON connection closed")
        data += chunk
    return data


def rcon(host, port, password, commands):
    s = socket.create_connection((host, port), timeout=30)

    def send(t, payload):
        data = struct.pack("<ii", 1, t) + payload.encode() + b"\x00\x00"
        s.sendall(struct.pack("<i", len(data)) + data)
        ln = struct.unpack("<i", _recv_exact(s, 4))[0]
        body = _recv_exact(s, ln)
        # body = request id (4) + type (4) + payload + two NUL bytes
        return body[8:-2].decode("utf-8", "replace")

    send(3, password)
    for cmd in commands:
        out = send(2, cmd)
        print(f"> {cmd}\n{out}", flush=True)
    s.close()


if __name__ == "__main__":
    rcon("127.0.0.1", 25575, "dwurdytest", sys.argv[1:])
