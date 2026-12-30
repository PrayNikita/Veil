use std::{io::Error, string::FromUtf8Error};

#[derive(Debug, Clone)]
pub struct ModuleTag {
    has_padding: bool,
    buffer: Vec<u8>,
}

impl ModuleTag {
    pub fn new(has_padding: bool, buffer: Vec<u8>) -> ModuleTag {
        ModuleTag {
            has_padding,
            buffer,
        }
    }

    pub fn to_string(&self) -> Result<String, FromUtf8Error> {
        Ok(String::from_utf8(self.buffer.clone())?)
    }

    pub fn get_has_padding(&self) -> bool {
        self.has_padding
    }

    pub fn get_size(&self) -> usize {
        self.buffer.len()
    }

    pub fn get_buffer(&self) -> &Vec<u8> {
        &self.buffer
    }

    pub fn set_buffer(&mut self, buffer: Vec<u8>) {
        self.buffer = buffer;
    }
}

#[derive(Debug, Clone)]
pub struct ValdiModule {
    tags: Vec<(ModuleTag, ModuleTag)>, // file name => file content
}

impl ValdiModule {
    pub fn parse(buffer: Vec<u8>) -> Result<ValdiModule, Error> {
        if buffer.len() < 8 {
            return Err(Error::new(std::io::ErrorKind::InvalidData, "Buffer too small"));
        }
        let mut offset = 0;
        let magic = u32::from_be_bytes([buffer[offset], buffer[offset + 1], buffer[offset + 2], buffer[offset + 3]]);

        offset += 4;

        if magic != 0x33c60001 {
            return Err(Error::new(std::io::ErrorKind::InvalidData, "Invalid magic"));
        }

        // skip content length
        offset += 4;

        fn read_u32(buffer: &[u8], offset: &mut usize) -> Result<(u32, bool), Error> {
            let end = offset
                .checked_add(4)
                .filter(|end| *end <= buffer.len())
                .ok_or_else(|| Error::new(std::io::ErrorKind::UnexpectedEof, "Truncated tag header"))?;
            let bytes = [buffer[*offset], buffer[*offset + 1], buffer[*offset + 2], buffer[*offset + 3]];
            let value = u32::from_be_bytes(bytes);
            let has_padding = (value & 0x80000000) != 0;
            let tag_size = value & 0x7FFFFFFF;

            *offset = end;
            Ok((tag_size, has_padding))
        }

        let mut tags = Vec::new();

        while offset < buffer.len() {
            let (tag_size, has_padding) = read_u32(&buffer, &mut offset)?;
            let tag_size = tag_size as usize;
            let tag_end = offset
                .checked_add(tag_size)
                .filter(|end| *end <= buffer.len())
                .ok_or_else(|| Error::new(std::io::ErrorKind::UnexpectedEof, "Truncated tag payload"))?;
            let tag_buffer = buffer[offset..tag_end].to_vec();
            offset = tag_end;

            let padding = 4 - (tag_size % 4);

            if padding != 4 {
                offset = offset.saturating_add(padding).min(buffer.len());
            }

            tags.push(ModuleTag::new(has_padding, tag_buffer));
        }

        if tags.len() % 2 != 0 {
            return Err(Error::new(std::io::ErrorKind::InvalidData, "Odd number of tags"));
        }

        let tags = tags.chunks(2).map(|chunk| {
            (chunk[0].clone(), chunk[1].clone())
        }).collect();

        Ok(ValdiModule {
            tags,
        })
    }

    pub fn to_bytes(&self) -> Vec<u8> {
        let mut tag_buffer = Vec::new();

        fn write_u32(buffer: &mut Vec<u8>, value: u32, has_padding: bool) {
            let encoded_value = (value & 0x7FFFFFFF) | if has_padding { 0x80000000 } else { 0 };
            buffer.extend_from_slice(&encoded_value.to_be_bytes());
        }

        fn write_tag(buffer: &mut Vec<u8>, tag: ModuleTag) {
            write_u32(buffer, tag.get_size() as u32, tag.get_has_padding());
            buffer.extend(tag.get_buffer());

            let padding = 4 - (tag.get_size() % 4);

            if padding != 4 {
                for _ in 0..padding {
                    buffer.push(0);
                }
            }
        }

        for (tag1, tag2) in &self.tags {
            write_tag(&mut tag_buffer, tag1.clone());
            write_tag(&mut tag_buffer, tag2.clone());
        }

        let mut buffer = Vec::new();

        buffer.extend_from_slice(&[0x33, 0xc6, 0, 1]);
        buffer.extend_from_slice(&(tag_buffer.len() as u32).to_be_bytes());
        buffer.extend(tag_buffer);

        buffer
    }

    pub fn get_tags(&self) -> Vec<(ModuleTag, ModuleTag)> {
        self.tags.clone()
    }

    pub fn set_tags(&mut self, tags: Vec<(ModuleTag, ModuleTag)>) {
        self.tags = tags;
    }
}
