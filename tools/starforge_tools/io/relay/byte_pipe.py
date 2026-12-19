import socket
import threading

CHUNK_BYTES = 65536


def pump(source: socket.socket, sink: socket.socket) -> None:
    """Copies bytes one way until either side closes, then shuts the other way down too."""
    try:
        while chunk := source.recv(CHUNK_BYTES):
            sink.sendall(chunk)
    except OSError:
        pass
    finally:
        close_quietly(sink)
        close_quietly(source)


def close_quietly(connection: socket.socket) -> None:
    try:
        connection.shutdown(socket.SHUT_RDWR)
    except OSError:
        pass
    connection.close()


def pipe_both_ways(client: socket.socket, robot: socket.socket) -> list:
    threads = [
        threading.Thread(target=pump, args=(client, robot), daemon=True),
        threading.Thread(target=pump, args=(robot, client), daemon=True),
    ]
    for thread in threads:
        thread.start()
    return threads
