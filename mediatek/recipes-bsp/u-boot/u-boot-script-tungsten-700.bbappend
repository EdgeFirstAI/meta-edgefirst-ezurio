# Removes the gpu-mali.dtbo FIT configuration from the boot script.
do_compile:prepend() {
    sed -i 's/#conf-gpu-mali\.dtbo//' ${WORKDIR}/boot.cmd
}
