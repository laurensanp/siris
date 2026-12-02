Experimental, NVIDIA RTX only: Windows, and Linux without Frame Generation. Install, requirements and Lunar notes: [README](https://github.com/laurensanp/siris#readme). Replace `siris-1.4.0+mc26.3.jar` with this one; your settings stay.

## SIRIS 1.5.0

- **Linux (x86_64).** DLSS Super Resolution now runs on Linux, from the same jar: SIRIS picks the right files for your system. Thanks to v3rm1n0 (PR 12). Tested by v3rm1n0 before the last small fixes on an RTX 3060 (NixOS, Wayland, Prism Launcher); X11, other GPUs and Lunar on Linux are untested. Frame Generation and the DLSS presenter stay Windows only and are greyed out on Linux.
- **Windows.** Nothing changes in the game. The jar is larger because it carries NVIDIA's DLSS file for both systems.

Works with [WEITER](https://github.com/laurensanp/weiter) if you want Voxy LODs on Vulkan. It is not required.
