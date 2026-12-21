"""
Anvii Dashboard — Python Engine Entry Point
Called from Android MainActivity via Chaquopy.

This module loads the recovered Glory engine (.pyc files) and runs bot creation.
"""

import sys
import os

# Add engine assets to path so .pyc files can be imported
ENGINE_DIR = os.path.join(os.path.dirname(__file__), "..", "..", "assets", "engine")
if ENGINE_DIR not in sys.path:
    sys.path.insert(0, ENGINE_DIR)


def init_engine(data_dir: str = "/sdcard/AnviiData"):
    """Initialize the mobile bridge engine."""
    import mobile_bridge
    bridge = mobile_bridge.init_engine(data_dir)
    return bridge


def register_guest_only(region: str = "IND"):
    """Register a single guest account."""
    import account_creator
    result = account_creator.register_guest_only(region=region)
    return result


def create_bots(count: int = 8, region: str = "IND", guild_id: str = ""):
    """Create multiple bot accounts."""
    import mobile_bridge
    import account_creator

    # Init engine
    data_dir = "/sdcard/AnviiData"
    os.makedirs(data_dir, exist_ok=True)
    bridge = init_engine(data_dir)

    # Setup guild if provided
    if guild_id:
        try:
            bridge.handle_call("create_guild", guild_id=guild_id, region=region)
            bridge.handle_call("select_guild", guild_id=guild_id)
        except Exception as e:
            print(f"[Anvii] Guild setup skipped: {e}")

    # Create bots
    results = []
    for i in range(count):
        try:
            result = register_guest_only(region=region)
            results.append(result)
            print(f"[Anvii] Bot {i+1}/{count}: {result}")
        except Exception as e:
            print(f"[Anvii] Bot {i+1}/{count} failed: {e}")
            results.append(None)

    return results


if __name__ == "__main__":
    create_bots()
