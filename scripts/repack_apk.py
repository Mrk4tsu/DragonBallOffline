import argparse
import os
import zipfile


def main():
    repo_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    parser = argparse.ArgumentParser(description="Repack Ngoc Rong Offline APK with patched dex and Map 179 resources.")
    parser.add_argument("--base-apk", required=True, help="Path to base APK file.")
    parser.add_argument("--out", required=True, help="Path to output unsigned APK file.")
    args = parser.parse_args()

    dex_dir = os.path.join(repo_root, "patched_dex")
    res179 = os.path.join(repo_root, "map179_res")

    replacements = {
        "classes5.dex": open(os.path.join(dex_dir, "classes5_patched.dex"), "rb").read(),
        "classes8.dex": open(os.path.join(dex_dir, "classes8_patched.dex"), "rb").read(),
        "classes12.dex": open(os.path.join(dex_dir, "classes12_patched.dex"), "rb").read(),
        "classes13.dex": open(os.path.join(dex_dir, "classes13_patched.dex"), "rb").read(),
        "classes21.dex": open(os.path.join(dex_dir, "classes21_patched.dex"), "rb").read(),
        "mymap/179": open(os.path.join(res179, "mymap_179"), "rb").read(),
        "map/tile_set_info": open(os.path.join(res179, "tile_set_info"), "rb").read(),
        "x1/t/33.png": open(os.path.join(res179, "x1_t_33.png"), "rb").read(),
        "x3/t/33.png": open(os.path.join(res179, "x3_t_33.png"), "rb").read(),
    }
    extras = {
        f"x1/bg/b{i}.png": open(os.path.join(res179, f"x1_b{i}.png"), "rb").read()
        for i in range(200, 205)
    }
    extras.update({
        f"x3/bg/b{i}.png": open(os.path.join(res179, f"x3_b{i}.png"), "rb").read()
        for i in range(200, 205)
    })
    extra_dex = open(os.path.join(dex_dir, "classes22.dex"), "rb").read()

    out_dir = os.path.dirname(os.path.abspath(args.out))
    if out_dir:
        os.makedirs(out_dir, exist_ok=True)

    dex_compress_type = zipfile.ZIP_DEFLATED
    written = set()
    wrote_c22 = False
    with zipfile.ZipFile(args.base_apk, "r") as zin, zipfile.ZipFile(args.out, "w") as zout:
        for item in zin.infolist():
            name = item.filename
            if name.startswith("META-INF/") and (
                name == "META-INF/MANIFEST.MF"
                or name.endswith((".SF", ".RSA", ".DSA", ".EC"))
            ):
                continue
            if name == "classes21.dex":
                dex_compress_type = item.compress_type
            zi = zipfile.ZipInfo(name, date_time=item.date_time)
            zi.compress_type = item.compress_type
            zi.external_attr = item.external_attr
            zi.flag_bits = item.flag_bits
            if name == "classes22.dex":
                zout.writestr(zi, extra_dex, compress_type=item.compress_type)
                wrote_c22 = True
            elif name in replacements:
                zout.writestr(zi, replacements[name], compress_type=item.compress_type)
            elif name in extras:
                zout.writestr(zi, extras[name], compress_type=item.compress_type)
                written.add(name)
            else:
                zout.writestr(zi, zin.read(name), compress_type=item.compress_type)
        for name, data in extras.items():
            if name not in written:
                zie = zipfile.ZipInfo(name)
                zie.compress_type = zipfile.ZIP_DEFLATED
                zout.writestr(zie, data, compress_type=zipfile.ZIP_DEFLATED)
        if not wrote_c22:
            zi22 = zipfile.ZipInfo("classes22.dex")
            zi22.compress_type = dex_compress_type
            zout.writestr(zi22, extra_dex, compress_type=dex_compress_type)

    print(
        f"Repacked {args.out} from {args.base_apk} ({os.path.getsize(args.out)} bytes), "
        f"replaced {list(replacements.keys())} + extras {list(extras.keys())} + classes22.dex ({len(extra_dex)} bytes)"
    )


if __name__ == "__main__":
    main()
