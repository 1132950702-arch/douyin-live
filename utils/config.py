import json
import os

CONFIG_FILE = "config.json"

DEFAULT_CONFIG = {
    "live_url": "https://live.douyin.com/your_room_id",
    "thank_messages": [
        "颜值+1", "实力+1", "魅力+1", "人气+1", "才艺+1"
    ],
    "icon_path": "",
    "window_width": 400,
    "window_height": 600,
    "font_size": 24,
    "text_color": "#FFFFFF",
    "bg_color": "#00000000"  # Transparent by default
}

class ConfigManager:
    def __init__(self):
        self.config = DEFAULT_CONFIG.copy()
        self.load()

    def load(self):
        if os.path.exists(CONFIG_FILE):
            try:
                with open(CONFIG_FILE, 'r', encoding='utf-8') as f:
                    data = json.load(f)
                    self.config.update(data)
            except Exception as e:
                print(f"Error loading config: {e}")

    def save(self):
        try:
            with open(CONFIG_FILE, 'w', encoding='utf-8') as f:
                json.dump(self.config, f, indent=4, ensure_ascii=False)
        except Exception as e:
            print(f"Error saving config: {e}")

    def get(self, key):
        return self.config.get(key, DEFAULT_CONFIG.get(key))

    def set(self, key, value):
        self.config[key] = value
        self.save()

# Global instance
config = ConfigManager()
