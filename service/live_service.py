import threading
import time
import random
from PyQt6.QtCore import QObject, pyqtSignal

class LiveService(QObject):
    # Signals
    on_like = pyqtSignal(str, int, str)  # nickname, count, thank_message
    on_error = pyqtSignal(str)

    def __init__(self):
        super().__init__()
        self.running = False

    def start(self, url):
        self.running = True

    def stop(self):
        self.running = False


class MockLiveService(LiveService):
    """
    Simulates a live stream for testing UI
    """
    def start(self, url):
        super().start(url)
        self.thread = threading.Thread(target=self._mock_loop, daemon=True)
        self.thread.start()

    def _mock_loop(self):
        names = ["UserA", "UserB", "UserC", "Dancer", "Singer"]
        
        while self.running:
            delay = random.uniform(0.5, 3.0)
            time.sleep(delay)
            
            if not self.running:
                break
                
            nickname = random.choice(names)
            count = random.randint(1, 10)
            # Signal will be emitted to be handled by UI
            # In real app, we verify Thank Messages in Config, but here we just pass a placeholder
            # The UI logic will attach the thank message
            
            # Since we are in a thread, we emit signal which is thread-safe in PyQt
            self.on_like.emit(nickname, count, "")

